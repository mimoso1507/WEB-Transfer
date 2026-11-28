package com.transfer.navegador;

import android.app.Activity;
import android.webkit.JavascriptInterface;
import android.widget.Toast;

/**
 * Recibe desde la pagina los archivos que ella crea en memoria (direcciones blob: o data:),
 * por ejemplo un video grabado con MediaRecorder, y los guarda en Descargas/Navegador.
 * La pagina los manda en partes en base64 (ver MainActivity.PAGE_HELPERS).
 */
final class BlobBridge {
    private final Activity act;

    BlobBridge(Activity act) { this.act = act; }

    @JavascriptInterface
    public int begin(String name, String mime, double size) {
        return Downloader.beginStream(act, name, mime, (long) size);
    }

    @JavascriptInterface
    public void chunk(int id, String base64) {
        Downloader.chunkStream(act, id, base64);
    }

    @JavascriptInterface
    public void end(int id, boolean ok) {
        Downloader.endStream(act, id, ok);
    }

    @JavascriptInterface
    public void fail() {
        act.runOnUiThread(() -> Toast.makeText(act, "No se pudo leer el archivo que creo la pagina.", Toast.LENGTH_LONG).show());
    }
}
