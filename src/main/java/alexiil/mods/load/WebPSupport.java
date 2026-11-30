package alexiil.mods.load;

import java.util.Iterator;

import javax.imageio.ImageIO;
import javax.imageio.spi.IIORegistry;
import javax.imageio.spi.ImageReaderSpi;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import com.twelvemonkeys.imageio.plugins.webp.WebPImageReaderSpi;

/* this class was stolen from custom main menu */
public final class WebPSupport {

    private static final Logger log = LogManager.getLogger(Lib.Mod.ID);

    private static volatile boolean initialized = false;

    private WebPSupport() {}

    public static synchronized void init() {
        if (initialized) {
            return;
        }
        initialized = true;

        try {
            IIORegistry registry = IIORegistry.getDefaultInstance();
            boolean found = false;
            Iterator<ImageReaderSpi> providers = registry.getServiceProviders(ImageReaderSpi.class, false);
            while (providers.hasNext()) {
                ImageReaderSpi provider = providers.next();
                if (provider instanceof WebPImageReaderSpi
                        || provider.getClass().getName().endsWith("WebPImageReaderSpi")) {
                    found = true;
                    break;
                }
            }

            if (!found) {
                registry.registerServiceProvider(new WebPImageReaderSpi());
            }

            ImageIO.scanForPlugins();
            log.info("Initialized WebP image support successfully.");
        } catch (Throwable t) {
            log.warn("Failed to initialize WebP image support: " + t.getMessage());
        }
    }

    public static void main(String[] args) {
        init();
        if (args.length > 0) {
            try {
                java.awt.image.BufferedImage img = ImageIO.read(new java.io.File(args[0]));
                System.out.println("WebP loaded: " + img + " dimensions: " + img.getWidth() + "x" + img.getHeight());
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            System.out.println("WebP readers:");
            Iterator<javax.imageio.ImageReader> it = ImageIO.getImageReadersByFormatName("webp");
            while (it.hasNext()) {
                System.out.println(" - " + it.next());
            }
        }
    }
}
