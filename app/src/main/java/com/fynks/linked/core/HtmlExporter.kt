package com.fynks.linked.core

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Produces a self-contained HTML file with no external resources. */
object HtmlExporter {
    /** The clipboard and textarea representation: one original URL per line. */
    fun urls(links: List<SavedLink>): String = links.joinToString("\n") { it.url }

    fun fileName(now: Long = System.currentTimeMillis()): String {
        val date = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date(now))
        return "linked-$date.html"
    }

    fun export(links: List<SavedLink>, now: Long = System.currentTimeMillis()): String {
        val date = SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(now))
        val count = if (links.size == 1) "1 link" else "${links.size} links"
        val urlList = urls(links)
        return buildString {
            append("<!doctype html>\n")
            append("<html lang=\"en\">\n<head>\n")
            append("<meta charset=\"utf-8\">\n")
            append("<meta name=\"viewport\" content=\"width=device-width, initial-scale=1\">\n")
            append("<title>linked</title>\n")
            append("<style>\n")
            append("body{max-width:720px;margin:40px auto;padding:0 24px;color:#1d1d1b;background:#fafaf7;font:16px/1.5 system-ui,sans-serif}\n")
            append("h1{font-size:28px;margin:0 0 8px} h2{font-size:18px;margin:0 0 12px} .meta{color:#686861;margin:0 0 28px}\n")
            append("ul{list-style:none;padding:0;margin:0} li{border:1px solid #e2e2db;border-radius:12px;padding:16px;margin:0 0 12px;background:#fff}\n")
            append("a{color:#1d1d1b;font-weight:600;text-decoration:none;overflow-wrap:anywhere} .url{display:block;color:#686861;font-size:14px;margin-top:6px;overflow-wrap:anywhere}\n")
            append(".url-list{margin:0 0 28px} textarea{box-sizing:border-box;width:100%;min-height:180px;padding:12px;border:1px solid #e2e2db;border-radius:10px;background:#fff;color:#1d1d1b;font:14px/1.5 ui-monospace,SFMono-Regular,Consolas,monospace;resize:vertical}\n")
            append("button{margin-top:12px;padding:10px 16px;border:0;border-radius:10px;background:#1d1d1b;color:#fff;font:600 14px system-ui,sans-serif;cursor:pointer} .copy-status{display:inline-block;margin-left:12px;color:#686861;font-size:14px}\n")
            append("</style>\n</head>\n<body>\n")
            append("<h1>linked</h1>\n")
            append("<p class=\"meta\">").append(count).append(" | ").append(escape(date)).append("</p>\n")
            append("<section class=\"url-list\" aria-labelledby=\"url-list-title\">\n")
            append("<h2 id=\"url-list-title\">All URLs</h2>\n")
            append("<textarea id=\"links\" readonly spellcheck=\"false\" aria-label=\"All saved URLs\">")
            append(escape(urlList))
            append("</textarea>\n")
            append("<button type=\"button\" id=\"copy-links\">Copy all links</button>")
            append("<span id=\"copy-status\" class=\"copy-status\" role=\"status\" aria-live=\"polite\"></span>\n")
            append("</section>\n")
            append("<ul>\n")
            links.forEach { link ->
                append("<li><a href=\"").append(escape(link.url)).append("\">")
                append(escape(link.title)).append("</a>")
                append("<span class=\"url\">").append(escape(link.url)).append("</span></li>\n")
            }
            append("</ul>\n")
            append("<script>\n")
            append("document.getElementById('copy-links').addEventListener('click', async function () {\n")
            append("  const field = document.getElementById('links');\n")
            append("  const status = document.getElementById('copy-status');\n")
            append("  let copied = false;\n")
            append("  try {\n")
            append("    if (navigator.clipboard && window.isSecureContext) {\n")
            append("      try { await navigator.clipboard.writeText(field.value); copied = true; } catch (error) {}\n")
            append("    }\n")
            append("    if (!copied) {\n")
            append("      field.focus(); field.select(); copied = document.execCommand('copy');\n")
            append("    }\n")
            append("  } catch (error) { copied = false; }\n")
            append("  status.textContent = copied ? 'Copied' : 'Select and copy';\n")
            append("});\n")
            append("</script>\n")
            append("</body>\n</html>\n")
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
