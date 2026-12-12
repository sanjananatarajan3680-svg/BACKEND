package com.time.docaccess.dto;

public record DownloadedFile(String fileName, String contentType, byte[] data) {
}
