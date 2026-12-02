package com.geekyhacker.ffmpeg;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class FfprobeParseTest {

    private static final String JSON = """
            {
              "streams": [
                {"index": 0, "codec_name": "h264", "codec_type": "video",
                 "width": 1920, "height": 1080, "r_frame_rate": "30000/1001",
                 "pix_fmt": "yuv420p"},
                {"index": 1, "codec_name": "aac", "codec_type": "audio",
                 "r_frame_rate": "0/0", "sample_rate": "48000"}
              ],
              "format": {"format_name": "mov,mp4,m4a,3gp,3g2,mj2", "duration": "10.500000",
                         "size": "1048576", "bit_rate": "799000", "probe_score": 100}
            }
            """;

    @Test
    void mapsFfprobeJsonToRecords() {
        ProbeResult result = Ffprobe.parse(JSON);

        assertEquals(10.5, result.format().durationSeconds(), 0.0001);
        assertEquals(2, result.streams().size());

        var video = result.streams().get(0);
        assertEquals("video", video.codecType());
        assertEquals(1920, video.width());
        assertEquals(29.97, video.frameRate().orElseThrow(), 0.01);

        var audio = result.streams().get(1);
        assertNull(audio.width());
        assertTrue(audio.frameRate().isEmpty());
    }
}
