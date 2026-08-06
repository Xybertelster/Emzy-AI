package com.emzyai.controlcenter

import fi.iki.elonen.NanoHTTPD
import java.io.File

class LocalHttpServer(port: Int, private val storagePath: String) : NanoHTTPD(port) {
    override fun serve(session: IHTTPSession?): Response {
        if (session == null) return newFixedLengthResponse(Response.Status.BAD_REQUEST, MIME_PLAINTEXT, "no session")
        val uri = session.uri
        if (uri == "/status") {
            return newFixedLengthResponse(Response.Status.OK, MIME_PLAINTEXT, "ok")
        }
        if (uri == "/deploy" && session.method == Method.POST) {
            // Read request body
            val files = HashMap<String, String>()
            try {
                session.parseBody(files)
                val postData = files["postData"] ?: ""
                // save bundle
                val f = File(storagePath, "local_deployed_bundle.json")
                f.writeText(postData)
                return newFixedLengthResponse(Response.Status.OK, MIME_PLAINTEXT, "deployed")
            } catch (e: Exception) {
                return newFixedLengthResponse(Response.Status.INTERNAL_ERROR, MIME_PLAINTEXT, "error: ${e.message}")
            }
        }
        return newFixedLengthResponse(Response.Status.NOT_FOUND, MIME_PLAINTEXT, "not found")
    }
}
