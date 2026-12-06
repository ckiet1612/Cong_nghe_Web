package com.leather.controller;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;

@WebServlet(name = "ImageController", urlPatterns = {"/uploads/*"})
public class ImageController extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        String path = request.getPathInfo();
        if (path == null || path.length() < 2) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String fileName = path.substring(1);
        if (!fileName.matches("[A-Za-z0-9-]+\\.(jpg|jpeg|png|webp)")) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        File file = new File(System.getProperty("user.home") + "/leather-shop-uploads", fileName);
        if (!file.isFile()) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        String mime = getServletContext().getMimeType(fileName);
        if (mime == null) {
            mime = fileName.endsWith(".webp") ? "image/webp" : "application/octet-stream";
        }
        response.setContentType(mime);
        response.setContentLengthLong(file.length());
        response.setHeader("Cache-Control", "public, max-age=86400");
        try (OutputStream out = response.getOutputStream()) {
            Files.copy(file.toPath(), out);
        }
    }
}
