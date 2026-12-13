package vn.cgnn.admin.util

import android.content.Context
import android.print.PrintAttributes
import android.print.PrintManager
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import vn.cgnn.admin.data.model.NfcGuideCardData
import vn.cgnn.admin.data.model.NfcGuideContent

object NfcGuideHtmlBuilder {
    private fun escapeHtml(value: String): String = value
        .replace("&", "&amp;")
        .replace("<", "&lt;")
        .replace(">", "&gt;")
        .replace("\"", "&quot;")
        .replace("'", "&#39;")

    private fun formatQrCaption(text: String): String =
        escapeHtml(text).replace(Regex("\\b(Camera|Zalo)\\b"), "<b>$1</b>")

    private fun formatPlatformLabel(text: String): String {
        val safe = escapeHtml(text)
        val parenIndex = safe.indexOf('(')
        if (parenIndex <= 0) return "<b>$safe</b>"
        return "<b>${safe.substring(0, parenIndex).trimEnd()}</b> ${safe.substring(parenIndex)}"
    }

    fun diffContent(content: NfcGuideContent): JsonObject {
        val def = NfcGuideContent.DEFAULT
        return buildJsonObject {
            if (content.title.trim().ifEmpty { def.title } != def.title) put("title", content.title.trim())
            if (content.subtitle.trim().ifEmpty { def.subtitle } != def.subtitle) put("subtitle", content.subtitle.trim())
            if (content.forLabel.trim().ifEmpty { def.forLabel } != def.forLabel) put("for_label", content.forLabel.trim())
            if (content.step1Title.trim().ifEmpty { def.step1Title } != def.step1Title) put("step1_title", content.step1Title.trim())
            if (content.step1Way1Title.trim().ifEmpty { def.step1Way1Title } != def.step1Way1Title) put("step1_way1_title", content.step1Way1Title.trim())
            if (content.step1Text.trim().ifEmpty { def.step1Text } != def.step1Text) put("step1_text", content.step1Text.trim())
            if (content.step1Way2Title.trim().ifEmpty { def.step1Way2Title } != def.step1Way2Title) put("step1_way2_title", content.step1Way2Title.trim())
            if (content.androidLabel.trim().ifEmpty { def.androidLabel } != def.androidLabel) put("android_label", content.androidLabel.trim())
            if (content.androidStoreHint.trim().ifEmpty { def.androidStoreHint } != def.androidStoreHint) put("android_store_hint", content.androidStoreHint.trim())
            if (content.androidAppName.trim().ifEmpty { def.androidAppName } != def.androidAppName) put("android_app_name", content.androidAppName.trim())
            if (content.iosLabel.trim().ifEmpty { def.iosLabel } != def.iosLabel) put("ios_label", content.iosLabel.trim())
            if (content.iosStoreHint.trim().ifEmpty { def.iosStoreHint } != def.iosStoreHint) put("ios_store_hint", content.iosStoreHint.trim())
            if (content.iosAppName.trim().ifEmpty { def.iosAppName } != def.iosAppName) put("ios_app_name", content.iosAppName.trim())
            if (content.step2Title.trim().ifEmpty { def.step2Title } != def.step2Title) put("step2_title", content.step2Title.trim())
            if (content.step2Text.trim().ifEmpty { def.step2Text } != def.step2Text) put("step2_text", content.step2Text.trim())
            if (content.step2Note.trim().ifEmpty { def.step2Note } != def.step2Note) put("step2_note", content.step2Note.trim())
            if (content.step3Title.trim().ifEmpty { def.step3Title } != def.step3Title) put("step3_title", content.step3Title.trim())
            if (content.phone.trim().ifEmpty { def.phone } != def.phone) put("phone", content.phone.trim())
            if (content.step3Text.trim().ifEmpty { def.step3Text } != def.step3Text) put("step3_text", content.step3Text.trim())
            if (content.step3Subtext.trim().ifEmpty { def.step3Subtext } != def.step3Subtext) put("step3_subtext", content.step3Subtext.trim())
            if (content.wish.trim().ifEmpty { def.wish } != def.wish) put("wish", content.wish.trim())
        }
    }

    private const val CSS = """
@page { size: 75mm 130mm; margin: 0; }
* { box-sizing: border-box; }
html, body { margin: 0; padding: 0; background: #fff; font-family: "Segoe UI", Arial, sans-serif; color: #000; -webkit-print-color-adjust: exact; print-color-adjust: exact; }
.page { width: 75mm; height: 129mm; display: flex; align-items: center; justify-content: center; overflow: hidden; break-after: page; }
.page:last-child { break-after: auto; }
.slip { flex: 0 0 auto; zoom: 0.47; width: 590px; background: #fff; padding: 12px 24px 10px; display: flex; flex-direction: column; gap: 10px; overflow: hidden; break-inside: avoid; }
.head { display: flex; align-items: center; justify-content: center; gap: 18px; padding: 0 4px; }
.head svg { width: 98px; height: auto; flex: 0 0 auto; }
.title { max-width: 345px; line-height: 0.96; }
.title b { display: block; font-family: "Arial Black", "Segoe UI", Arial, sans-serif; font-weight: 900; font-size: 46px; letter-spacing: -0.6px; text-transform: uppercase; color: #000; }
.title span { display: block; margin-top: 5px; font-family: "Arial Black", "Segoe UI", Arial, sans-serif; font-weight: 900; font-size: 24px; letter-spacing: 0.2px; text-transform: uppercase; color: #000; }
.customer { text-align: center; font-size: 20px; border: 2.5px solid #000; border-radius: 14px; padding: 9px 14px; background: #f2f2f2; color: #000; overflow-wrap: anywhere; }
.customer small { font-weight: 800; font-size: 20px; color: #000; margin-right: 6px; }
.customer strong { font-weight: 900; text-transform: uppercase; color: #000; }
.step { position: relative; border: 3px solid #000; border-radius: 18px; margin-top: 14px; background: #fff; }
.step1 { padding: 32px 12px 12px; }
.step2 { padding: 32px 18px 14px; }
.badge { position: absolute; left: -6px; top: -24px; display: flex; align-items: center; }
.badge .n { width: 52px; height: 52px; border-radius: 50%; background: #000; color: #fff; border: 3px solid #fff; font-family: "Arial Black", "Segoe UI", sans-serif; font-weight: 900; font-size: 30px; display: grid; place-items: center; z-index: 1; }
.badge .t { margin-left: -14px; padding: 8px 22px 8px 24px; background: #000; color: #fff; font-weight: 900; font-size: 20px; letter-spacing: 0.2px; border-radius: 0 999px 999px 0; white-space: nowrap; text-transform: uppercase; }
.step1-grid { display: grid; grid-template-columns: 49% 51%; align-items: stretch; }
.way1 { padding-right: 10px; display: flex; flex-direction: column; align-items: center; }
.way2 { border-left: 2.5px dotted #000; padding-left: 12px; display: flex; flex-direction: column; justify-content: center; }
.way-title { margin: 0 0 10px; font-size: 15.5px; font-weight: 900; text-transform: uppercase; text-align: center; color: #000; letter-spacing: -0.2px; }
.qr-row { display: flex; align-items: center; justify-content: center; gap: 8px; width: 100%; }
.scan-ico svg { width: 34px; height: auto; display: block; }
.qr { width: 188px; height: 188px; border: 2.5px solid #000; border-radius: 12px; padding: 5px; background: #fff; line-height: 0; flex: 0 0 auto; }
.qr svg, .qr img { width: 100%; height: 100%; display: block; }
.qr-caption { margin: 8px auto 0; max-width: 182px; text-align: center; font-size: 15px; line-height: 1.3; font-weight: 700; color: #000; }
.qr-caption b { font-weight: 900; }
.platform { font-size: 14.5px; font-weight: 700; line-height: 1.25; color: #000; margin: 0 0 6px; }
.platform b { font-weight: 900; }
.platform + .store-card { margin-bottom: 11px; }
.store-group:last-child .store-card { margin-bottom: 0; }
.store-card { border: 2.2px solid #000; border-radius: 11px; padding: 7px 9px; background: #fff; display: flex; align-items: center; gap: 8px; }
.store-card svg { width: 32px; height: 32px; flex: 0 0 auto; }
.store-text { min-width: 0; line-height: 1.22; }
.store-hint { display: block; font-size: 13.5px; font-weight: 700; color: #000; }
.store-name { display: block; font-size: 15.5px; font-weight: 900; color: #000; white-space: nowrap; }
.step2-lead { margin: 0 0 10px; font-size: 18px; font-weight: 900; color: #000; }
.code-box { border: 3px solid #000; border-radius: 12px; background: #fcf0bd; font-family: "Consolas", "Courier New", monospace; font-weight: 900; font-size: 46px; letter-spacing: 8px; line-height: 1.05; text-align: center; color: #000; -webkit-text-stroke: 1px #000; padding: 12px 6px 12px 14px; }
.code-note { margin: 9px 0 0; text-align: center; font-size: 16px; font-weight: 800; color: #000; }
.support-box { background: #000; color: #fff; border-radius: 18px; padding: 14px 16px; text-align: center; display: flex; flex-direction: column; align-items: center; gap: 6px; margin-top: 2px; }
.support-title { display: flex; align-items: center; justify-content: center; gap: 8px; color: #f6d167; font-size: 17px; font-weight: 900; text-transform: uppercase; letter-spacing: 0.2px; }
.support-title svg { width: 22px; height: 22px; flex: 0 0 auto; }
.support-phone-row { display: flex; align-items: center; justify-content: center; gap: 12px; margin: 1px 0; }
.support-phone-row svg { width: 42px; height: 42px; flex: 0 0 auto; }
.support-phone { font-family: "Arial Black", "Segoe UI", Arial, sans-serif; font-size: 46px; font-weight: 900; line-height: 1; letter-spacing: 1px; color: #fff; white-space: nowrap; }
.support-desc { font-size: 15.5px; font-weight: 800; color: #fff; line-height: 1.25; }
.support-sub { font-size: 17.5px; font-weight: 900; color: #fff; line-height: 1.25; }
.wish-bar { display: flex; align-items: center; justify-content: center; gap: 6px; text-align: center; font-style: italic; font-size: 15.5px; font-weight: 800; color: #000; line-height: 1.2; padding: 0 4px; }
.wish-bar svg { width: 18px; height: 18px; flex: 0 0 auto; }
"""

    private const val TRACTOR = """<svg viewBox="0 0 120 100"><path d="M26 10h41l7 28h19c4 0 7 3 7 7v18H16V40l10-30z" fill="#000"/><path d="M32 17h14v20H27zM52 17h12l5 20H52z" fill="#fff"/><circle cx="29" cy="70" r="24" fill="#000"/><circle cx="29" cy="70" r="10" fill="#fff"/><circle cx="29" cy="70" r="5" fill="#000"/><circle cx="91" cy="76" r="15" fill="#000"/><circle cx="91" cy="76" r="6" fill="#fff"/><circle cx="91" cy="76" r="3" fill="#000"/><rect x="46" y="61" width="36" height="8" fill="#000"/></svg>"""
    private const val PHONE_SCAN = """<svg viewBox="0 0 64 104"><rect x="4" y="4" width="56" height="96" rx="10" fill="#fff" stroke="#000" stroke-width="4.5"/><rect x="22" y="10" width="20" height="4.5" rx="2.2" fill="#000"/><path d="M16 40v-8h8M40 32h8v8M16 64v8h8M40 72h8v-8" fill="none" stroke="#000" stroke-width="3.6" stroke-linecap="round" stroke-linejoin="round"/><rect x="23" y="43" width="18" height="18" rx="2" fill="none" stroke="#000" stroke-width="3"/><rect x="29" y="49" width="6" height="6" fill="#000"/></svg>"""
    private const val PLAY_STORE = """<svg viewBox="0 0 48 48"><path d="M8 5.6c-.6.6-1 1.6-1 2.9v31c0 1.3.4 2.3 1 2.9l.2.2L25.6 25.2v-.4L8.2 5.4 8 5.6z" fill="#32bbff"/><path d="M31.4 31L25.6 25.2v-.4L31.4 19l.2.1 6.9 3.9c2 1.1 2 2.9 0 4l-6.9 3.9-.2.1z" fill="#ffbe00"/><path d="M31.6 30.9L25.6 25 8 42.6c.7.7 1.8.8 3.1.1l20.5-11.8z" fill="#ff3a44"/><path d="M31.6 19.1L11.1 7.3C9.8 6.6 8.7 6.7 8 7.4L25.6 25l6-5.9z" fill="#00e676"/></svg>"""
    private const val APP_STORE = """<svg viewBox="0 0 48 48"><rect x="2" y="2" width="44" height="44" rx="11" fill="#1c8ef9"/><path d="M25.6 11.2L15.4 29M22.4 11.2L32.6 29M12.2 29h23.6M13.5 34.4l2.2-3.8M34.5 34.4l-2.2-3.8" fill="none" stroke="#fff" stroke-width="4" stroke-linecap="round"/></svg>"""
    private const val GOLD_PHONE = """<svg viewBox="0 0 28 24"><path d="M4 11c0-4 4.5-6.5 10-6.5s10 2.5 10 6.5l-2.5 1.5c-.8 0-1.5-.6-1.8-1.4-.4-1-2.5-1.6-5.7-1.6s-5.3.6-5.7 1.6c-.3.8-1 1.4-1.8 1.4L4 11z" fill="#f6d167"/><path d="M9 12.5h10l3.5 5.5c.6 1 0 2.5-1.3 2.5H6.8c-1.3 0-1.9-1.5-1.3-2.5L9 12.5z" fill="#f6d167"/><circle cx="14" cy="16.5" r="2.2" fill="#000"/></svg>"""
    private const val GREEN_CALL = """<svg viewBox="0 0 48 48"><path d="M13 8l7 2.5 2 8-4.5 3a23 23 0 0 0 8.5 8.5l3-4.5 8 2 2.5 7c-.8 3.8-3.8 6-7.5 6C19.5 40.5 7.5 28.5 7.5 15.5c0-3.7 2.2-6.7 5.5-7.5z" fill="#74bc5a"/><path d="M28 11a9 9 0 0 1 9 9M28 16a4 4 0 0 1 4 4" fill="none" stroke="#74bc5a" stroke-width="3" stroke-linecap="round"/></svg>"""
    private const val WHEAT = """<svg viewBox="0 0 24 24"><path d="M5 20L19 6" stroke="#8aa856" stroke-width="1.8" stroke-linecap="round"/><ellipse cx="17.5" cy="7" rx="2.6" ry="1.4" transform="rotate(-45 17.5 7)" fill="#e7be4a"/><ellipse cx="12.5" cy="8.5" rx="2.7" ry="1.4" transform="rotate(-15 12.5 8.5)" fill="#e7be4a"/><ellipse cx="15.5" cy="11.5" rx="2.7" ry="1.4" transform="rotate(-75 15.5 11.5)" fill="#e7be4a"/><ellipse cx="9.5" cy="11.5" rx="2.7" ry="1.4" transform="rotate(-15 9.5 11.5)" fill="#e7be4a"/><ellipse cx="12.5" cy="14.5" rx="2.7" ry="1.4" transform="rotate(-75 12.5 14.5)" fill="#e7be4a"/></svg>"""

    fun buildHtml(cards: List<NfcGuideCardData>, content: NfcGuideContent): String {
        val c = content
        val pages = cards.joinToString("") { card ->
            val customerBlock = if (card.name.isNotBlank()) {
                """<div class="customer"><small>${escapeHtml(c.forLabel)}</small><strong>${escapeHtml(card.name)}</strong></div>"""
            } else ""
            val qr = QrCodeSvgGenerator.toSvg(card.link)
            """
            <div class="page">
              <article class="slip">
                <div class="head">$TRACTOR<div class="title"><b>${escapeHtml(c.title)}</b><span>${escapeHtml(c.subtitle)}</span></div></div>
                $customerBlock
                <section class="step step1">
                  <div class="badge"><span class="n">1</span><span class="t">${escapeHtml(c.step1Title)}</span></div>
                  <div class="step1-grid">
                    <div class="way1">
                      <h3 class="way-title">${escapeHtml(c.step1Way1Title)}</h3>
                      <div class="qr-row">
                        <div class="scan-ico">$PHONE_SCAN</div>
                        <div class="qr">$qr</div>
                      </div>
                      <p class="qr-caption">${formatQrCaption(c.step1Text)}</p>
                    </div>
                    <div class="way2">
                      <h3 class="way-title">${escapeHtml(c.step1Way2Title)}</h3>
                      <div class="store-group">
                        <p class="platform">&bull; ${formatPlatformLabel(c.androidLabel)}</p>
                        <div class="store-card">$PLAY_STORE<div class="store-text"><span class="store-hint">${escapeHtml(c.androidStoreHint)}</span><span class="store-name">${escapeHtml(c.androidAppName)}</span></div></div>
                      </div>
                      <div class="store-group">
                        <p class="platform">&bull; ${formatPlatformLabel(c.iosLabel)}</p>
                        <div class="store-card">$APP_STORE<div class="store-text"><span class="store-hint">${escapeHtml(c.iosStoreHint)}</span><span class="store-name">${escapeHtml(c.iosAppName)}</span></div></div>
                      </div>
                    </div>
                  </div>
                </section>
                <section class="step step2">
                  <div class="badge"><span class="n">2</span><span class="t">${escapeHtml(c.step2Title)}</span></div>
                  <p class="step2-lead">${escapeHtml(c.step2Text)}</p>
                  <div class="code-box">${escapeHtml(card.code)}</div>
                  <p class="code-note">${escapeHtml(c.step2Note)}</p>
                </section>
                <section class="support-box">
                  <div class="support-title">$GOLD_PHONE<span>${escapeHtml(c.step3Title)}</span></div>
                  <div class="support-phone-row">$GREEN_CALL<span class="support-phone">${escapeHtml(c.phone)}</span></div>
                  <div class="support-desc">${escapeHtml(c.step3Text)}</div>
                  <div class="support-sub">${escapeHtml(c.step3Subtext)}</div>
                </section>
                <div class="wish-bar"><span>${escapeHtml(c.wish)}</span>$WHEAT</div>
              </article>
            </div>
            """.trimIndent()
        }
        return """<!doctype html><html lang="vi"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width, initial-scale=1"><title>Hướng dẫn sử dụng thẻ đo đất</title><style>$CSS</style></head><body>$pages</body></html>"""
    }

    private var activePrintWebView: WebView? = null

    fun printHtml(context: Context, html: String, jobName: String = "Huong-dan-the-NFC-CGNN") {
        val webView = WebView(context)
        activePrintWebView = webView
        webView.webViewClient = object : WebViewClient() {
            override fun shouldOverrideUrlLoading(view: WebView?, request: WebResourceRequest?): Boolean = true

            override fun onPageFinished(view: WebView, url: String?) {
                val printManager = context.getSystemService(Context.PRINT_SERVICE) as PrintManager
                val adapter = view.createPrintDocumentAdapter(jobName)
                val customMedia = PrintAttributes.MediaSize(
                    "CGNN_75x130",
                    "Tem 75x130mm",
                    2953, // 75mm in mils
                    5118, // 130mm in mils
                )
                val attrs = PrintAttributes.Builder()
                    .setMediaSize(customMedia)
                    .setMinMargins(PrintAttributes.Margins.NO_MARGINS)
                    .build()
                printManager.print(jobName, adapter, attrs)
                activePrintWebView = null
            }
        }
        webView.loadDataWithBaseURL(null, html, "text/html; charset=utf-8", "UTF-8", null)
    }
}
