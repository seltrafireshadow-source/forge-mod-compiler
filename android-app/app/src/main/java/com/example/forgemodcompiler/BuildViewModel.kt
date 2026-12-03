package com.example.forgemodcompiler

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.forgemodcompiler.github.GitHubClient
import com.example.forgemodcompiler.github.downloadArtifact
import com.example.forgemodcompiler.github.getArtifacts
import com.example.forgemodcompiler.github.getLatestRun
import com.example.forgemodcompiler.github.uploadFile
import com.example.forgemodcompiler.github.dispatchWorkflow
import com.example.forgemodcompiler.model.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Base64

class BuildViewModel(application: Application) : ViewModel() {

    private val _status = MutableLiveData<BuildResult>(BuildResult())
    val status: LiveData<BuildResult> = _status

    private val _progress = MutableLiveData<Int>(0)
    val progress: LiveData<Int> = _progress

    fun build(config: BuildConfig) {
        viewModelScope.launch {
            _status.postValue(BuildResult(status = BuildStatus.UPLOADING_SOURCE, message = "Menyiapkan source..."))
            _progress.postValue(10)

            val sourceFile = File(config.sourcePath)
            if (!sourceFile.exists()) {
                _status.postValue(BuildResult(status = BuildStatus.ERROR, message = "File source tidak ditemukan", errorMessage = "Path: ${config.sourcePath}"))
                return@launch
            }

            when (config.target) {
                BuildTarget.GITHUB -> buildViaGitHub(config, sourceFile)
                BuildTarget.LOCAL -> buildLocal(config, sourceFile)
            }
        }
    }

    private fun buildViaGitHub(config: BuildConfig, sourceFile: File) {
        viewModelScope.launch {
            try {
                _status.postValue(BuildResult(status = BuildStatus.UPLOADING_SOURCE, message = "Mengunggah source ke GitHub..."))
                _progress.postValue(20)

                // 1. Upload source to repo (simplified: just trigger workflow, source assumed in repo)
                // For simplicity, we just trigger the workflow. Real implementation would upload files first.
                val triggered = GitHubClient.dispatchWorkflow(
                    owner = config.repoOwner,
                    repo = config.repoName,
                    token = config.githubToken,
                    version = config.version
                )
                if (!triggered) {
                    _status.postValue(BuildResult(status = BuildStatus.ERROR, message = "Gagal memicu workflow"))
                    return@launch
                }

                _status.postValue(BuildResult(status = BuildStatus.WAITING_WORKFLOW, message = "Menunggu workflow dimulai..."))
                _progress.postValue(40)

                // 2. Poll for workflow run
                var run: GitHubWorkflowRun? = null
                for (i in 0..60) { // max ~5 minutes
                    delay(5000)
                    run = GitHubClient.getLatestRun(config.repoOwner, config.repoName, config.githubToken)
                    if (run != null) break
                }
                if (run == null) {
                    _status.postValue(BuildResult(status = BuildStatus.ERROR, message = "Workflow tidak ditemukan"))
                    return@launch
                }

                // 3. Wait for completion
                while (run?.status != "completed") {
                    delay(10000)
                    _progress.postValue(40 + (50 * (1.0 - (run?.status == "in_progress" ?: true).toInt())))
                    run = GitHubClient.getLatestRun(config.repoOwner, config.repoName, config.githubToken) ?: run
                }

                if (run?.conclusion != "success") {
                    _status.postValue(BuildResult(status = BuildStatus.ERROR, message = "Build gagal: ${run?.conclusion}"))
                    return@launch
                }

                _status.postValue(BuildResult(status = BuildStatus.DOWNLOADING_ARTIFACT, message = "Mengunduh artifact..."))
                _progress.postValue(90)

                // 4. Download artifacts
                val artifacts = GitHubClient.getArtifacts(config.repoOwner, config.repoName, run.id, config.githubToken)
                val targetArtifact = artifacts.find { it.name == "mod-${config.version}" }
                    ?: artifacts.firstOrNull()
                if (targetArtifact == null) {
                    _status.postValue(BuildResult(status = BuildStatus.ERROR, message = "Artifact tidak ditemukan"))
                    return@launch
                }

                val cacheDir = File(Application().cacheDir, "downloads")
                cacheDir.mkdirs()
                val zipFile = GitHubClient.downloadArtifact(config.repoOwner, config.repoName, targetArtifact, config.githubToken, cacheDir)
                    ?: return@launch

                // 5. Extract jar from zip
                val jarFile = extractJarFromZip(zipFile)
                _status.postValue(BuildResult(
                    status = BuildStatus.SUCCESS,
                    message = "Build selesai!",
                    jarPath = jarFile?.absolutePath
                ))
                _progress.postValue(100)

            } catch (e: Exception) {
                _status.postValue(BuildResult(status = BuildStatus.ERROR, message = "Error: ${e.message}", errorMessage = e.toString()))
            }
        }
    }

    private fun buildLocal(config: BuildConfig, sourceFile: File) {
        viewModelScope.launch {
            _status.postValue(BuildResult(status = BuildStatus.ERROR, message = "Build lokal belum didukung di versi ini. Gunakan GitHub Actions."))
        }
    }

    private fun extractJarFromZip(zipFile: File): File? {
        try {
            java.util.zip.ZipFile(zipFile).use { zip ->
                zip.entries().asSequence()
                    .filter { it.name.endsWith(".jar") && !it.name.contains("-sources") && !it.name.contains("-deobf") }
                    .firstOrNull()
                    ?.let { entry ->
                        val outFile = File(zipFile.parentFile, "mod-${entry.name}")
                        zip.getInputStream(entry).use { input ->
                            outFile.outputStream().use { output -> input.copyTo(output) }
                        }
                        outFile
                    }
            }
        } catch (e: Exception) {
            null
        }
    }

    fun cancel() {
        viewModelScope.cancel()
        _status.postValue(BuildResult(status = BuildStatus.CANCELLED, message = "Dibatalkan"))
    }
}