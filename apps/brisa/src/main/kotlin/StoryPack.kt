package com.risinghq.brisa

import android.content.Context
import android.net.Uri
import org.json.JSONObject
import java.io.File
import java.util.zip.ZipInputStream

private fun readStory(file: File): Story {
    val data = JSONObject(file.readText())
    val prompts = data.getJSONArray("prompts")
    val phrases = data.getJSONArray("phrases")
    require(prompts.length() == 2 && phrases.length() == 3)
    return Story(data.getString("id"), data.getString("title"), data.getString("level"),
        data.getString("setup"), data.getString("vocabulary"),
        List(2) { index ->
            val row = prompts.getJSONObject(index)
            Prompt(row.getInt("time"), row.getString("question"), row.getString("hint"))
        }, List(3) { index ->
            val row = phrases.getJSONObject(index)
            Phrase(row.getInt("time"), row.getString("english"), row.getString("spanish"),
                row.getString("tip"), row.getString("example"))
        }, data.getString("conclusion"), data.getInt("duration"))
}

fun Context.importedStories() = File(filesDir, "stories").listFiles().orEmpty().mapNotNull {
    runCatching { readStory(File(it, "story.json")) }.getOrNull()
}

fun Context.importStory(uri: Uri): Story {
    val folder = File(filesDir, "stories").apply { mkdirs() }
    val stage = File.createTempFile("incoming", null, cacheDir)
    require(stage.delete() && stage.mkdir())
    try {
        val limits = mutableMapOf("story.json" to 65536, "audio.m4a" to 48000000, "turns.tsv" to 500000)
        ZipInputStream(requireNotNull(contentResolver.openInputStream(uri))).use { zip ->
            while (true) {
                val entry = zip.nextEntry ?: break
                var remaining = requireNotNull(limits.remove(entry.name))
                File(stage, entry.name).outputStream().use { output ->
                    val buffer = ByteArray(16384)
                    while (true) {
                        val count = zip.read(buffer)
                        if (count < 0) break
                        remaining -= count
                        require(remaining >= 0)
                        output.write(buffer, 0, count)
                    }
                }
            }
        }
        require(limits.isEmpty())
        val story = readStory(File(stage, "story.json"))
        require(story.id.matches(Regex("[a-zA-Z0-9_-]{11}")))
        val turns = readTurns(File(stage, "turns.tsv").readLines())
        require(story.duration > turns.last().start && story.prompts.all { it.time in 1 until story.duration })
        require(story.phrases.all { phrase -> turns.any { it.start == phrase.time } })
        val target = File(folder, story.id)
        require(!target.exists() && stage.renameTo(target))
        return story
    } finally {
        stage.deleteRecursively()
    }
}
