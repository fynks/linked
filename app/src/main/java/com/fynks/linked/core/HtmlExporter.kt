package com.fynks.linked.core

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Produces an HTML file with escaped link metadata and optional preview images. */
object HtmlExporter {
    fun fileName(now: Long = System.currentTimeMillis()): String {
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(now))
        return "linked-$date.html"
    }

    fun export(links: List<SavedLink>, now: Long = System.currentTimeMillis()): String {
        val date = SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(now))
        val count = if (links.size == 1) "1 link" else "${links.size} links"
        return buildString {
            append("<!doctype html>\n")
            append("<html lang=\"en\">\n<head>\n")
            append("<meta charset=\"utf-8\">\n")
            append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">\n")
            append("<title>linked</title>\n")
            append("<style>\n")
            append("body{max-width:720px;margin:40px auto;padding:0 24px;color:#1d1d1b;background:#fafaf7;font:16px/1.5 system-ui,sans-serif}\n")
            append("h1{font-size:28px;margin:0 0 8px} .meta{color:#686861;margin:0 0 28px}\n")
            append("ul{list-style:none;padding:0;margin:0} li{border:1px solid #e2e2db;border-radius:12px;padding:16px;margin:0 0 12px;background:#fff}\n")
            append("a{color:#1d1d1b;font-weight:600;text-decoration:none;overflow-wrap:anywhere} .url{display:block;color:#686861;font-size:14px;margin-top:6px;overflow-wrap:anywhere}\n")
            append("img.preview{width:96px;height:96px;object-fit:cover;border-radius:10px;margin-bottom:12px} .site{display:block;color:#686861;font-size:12px;margin-bottom:6px} .description{margin:8px 0 0;color:#686861;font-size:14px}\n")
            append("</style>\n</head>\n<body>\n")
            append("<h1>linked</h1>\n")
            append("<p class=\"meta\">").append(count).append(" | ").append(escape(date)).append("</p>\n")
            append("<ul>\n")
            links.forEach { link ->
                append("<li>")
                link.imageUrl?.let { imageUrl ->
                    append("<img class=\"preview\" src=\"").append(escape(imageUrl)).append("\" alt=\"\">")
                }
                if (link.siteName.isNotBlank()) {
                    append("<span class=\"site\">").append(escape(link.siteName)).append("</span>")
                }
                append("<a href=\"").append(escape(link.url)).append("\">")
                append(escape(link.title)).append("</a>")
                if (link.description.isNotBlank()) {
                    append("<p class=\"description\">").append(escape(link.description)).append("</p>")
                }
                append("<span class=\"url\">").append(escape(link.url)).append("</span></li>\n")
            }
            append("</ul>\n</body>\n</html>\n")
        }
    }

    private fun escape(value: String): String = buildString(value.length) {
        value.forEach { char ->
            when (char) {
                '&' -> append("&amp;")
                '<' -> append("&lt;")
                '>' -> append("&gt;")
                '"' -> append("&quot;")
                '\'' -> append("&#39;")
                else -> append(char)
            }
        }
    }
}
