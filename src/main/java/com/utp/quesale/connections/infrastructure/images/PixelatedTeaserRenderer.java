package com.utp.quesale.connections.infrastructure.images;

import com.utp.quesale.connections.domain.services.TeaserRenderer;
import org.springframework.stereotype.Component;

import javax.imageio.ImageIO;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.util.Optional;

@Component
public class PixelatedTeaserRenderer implements TeaserRenderer {
    static final int SIZE = 10;

    @Override
    public Optional<byte[]> render(byte[] photo) {
        if (photo == null || photo.length == 0) return Optional.empty();
        try {
            BufferedImage source = ImageIO.read(new ByteArrayInputStream(photo));
            if (source == null) return Optional.empty();
            int side = Math.min(source.getWidth(), source.getHeight());
            BufferedImage tiny = new BufferedImage(SIZE, SIZE, BufferedImage.TYPE_INT_RGB);
            Graphics2D graphics = tiny.createGraphics();
            graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            graphics.drawImage(source, 0, 0, SIZE, SIZE,
                    (source.getWidth() - side) / 2, (source.getHeight() - side) / 2,
                    (source.getWidth() + side) / 2, (source.getHeight() + side) / 2, null);
            graphics.dispose();
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            ImageIO.write(tiny, "png", out);
            return Optional.of(out.toByteArray());
        } catch (IOException ex) {
            return Optional.empty();
        }
    }
}
