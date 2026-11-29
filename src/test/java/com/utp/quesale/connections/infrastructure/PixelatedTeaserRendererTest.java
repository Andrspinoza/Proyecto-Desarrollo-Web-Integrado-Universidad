package com.utp.quesale.connections.infrastructure;

import com.utp.quesale.connections.infrastructure.images.PixelatedTeaserRenderer;
import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;

import static org.junit.jupiter.api.Assertions.*;

class PixelatedTeaserRendererTest {
    private final PixelatedTeaserRenderer renderer = new PixelatedTeaserRenderer();

    @Test
    void reducesThePhotoToTenByTenPixels() throws Exception {
        BufferedImage photo = new BufferedImage(400, 300, BufferedImage.TYPE_INT_RGB);
        var graphics = photo.createGraphics();
        graphics.setColor(Color.ORANGE);
        graphics.fillRect(0, 0, 400, 300);
        graphics.dispose();
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        ImageIO.write(photo, "jpg", out);

        byte[] teaser = renderer.render(out.toByteArray()).orElseThrow();

        BufferedImage result = ImageIO.read(new ByteArrayInputStream(teaser));
        assertEquals(10, result.getWidth());
        assertEquals(10, result.getHeight());
    }

    @Test
    void somethingThatIsNotAnImageGivesNothing() {
        assertTrue(renderer.render(new byte[]{1, 2, 3}).isEmpty());
        assertTrue(renderer.render(null).isEmpty());
    }
}
