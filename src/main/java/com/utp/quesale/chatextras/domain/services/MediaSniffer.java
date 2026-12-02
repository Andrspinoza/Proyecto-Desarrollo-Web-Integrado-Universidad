package com.utp.quesale.chatextras.domain.services;

public final class MediaSniffer {
    private MediaSniffer() {
    }

    public static String image(byte[] data) {
        if (data.length >= 3 && (data[0] & 0xFF) == 0xFF && (data[1] & 0xFF) == 0xD8 && (data[2] & 0xFF) == 0xFF) return "image/jpeg";
        if (data.length >= 8 && (data[0] & 0xFF) == 0x89 && data[1] == 'P' && data[2] == 'N' && data[3] == 'G') return "image/png";
        if (data.length >= 12 && data[0] == 'R' && data[1] == 'I' && data[2] == 'F' && data[3] == 'F'
                && data[8] == 'W' && data[9] == 'E' && data[10] == 'B' && data[11] == 'P') return "image/webp";
        throw new IllegalArgumentException("The photo must be a JPEG, PNG or WebP image");
    }

    public static String audio(byte[] data) {
        if (data.length >= 4 && (data[0] & 0xFF) == 0x1A && (data[1] & 0xFF) == 0x45 && (data[2] & 0xFF) == 0xDF && (data[3] & 0xFF) == 0xA3)
            return "audio/webm";
        if (data.length >= 4 && data[0] == 'O' && data[1] == 'g' && data[2] == 'g' && data[3] == 'S') return "audio/ogg";
        if (data.length >= 12 && data[4] == 'f' && data[5] == 't' && data[6] == 'y' && data[7] == 'p') return "audio/mp4";
        if (data.length >= 12 && data[0] == 'R' && data[1] == 'I' && data[2] == 'F' && data[3] == 'F'
                && data[8] == 'W' && data[9] == 'A' && data[10] == 'V' && data[11] == 'E') return "audio/wav";
        if (data.length >= 3 && data[0] == 'I' && data[1] == 'D' && data[2] == '3') return "audio/mpeg";
        throw new IllegalArgumentException("The voice note must be a WebM, Ogg, MP4, WAV or MP3 audio");
    }
}
