package com.github.crittscott.somegoogly.item.forge;

import com.github.crittscott.somegoogly.client.render.GooglyEyeItemRenderer;
import com.github.crittscott.somegoogly.item.GooglyEyeItem;

import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

import java.util.function.Consumer;

import javax.annotation.Nullable;

/**
 * Forge construction boundary for the registered Googly Eye item, with its 3D held-item renderer
 * attached through the {@code Item#initializeClient} override.
 */
public final class GooglyEyeItemFactoryImpl {

    private GooglyEyeItemFactoryImpl() {}

    /**
     * Creates the googly eye item with its 3D renderer attached through {@code initializeClient}.
     *
     * @param properties the item properties
     * @return the new item
     */
    public static GooglyEyeItem create(Item.Properties properties) {
        return new GooglyEyeItem(properties) {
            @Override
            public void initializeClient(Consumer<IClientItemExtensions> consumer) {
                // Render the item as the real 3D eye model (tinted by its AppearanceOverride,
                // googly when held).
                consumer.accept(
                        new IClientItemExtensions() {
                            @Nullable private GooglyEyeItemRenderer renderer;

                            @Override
                            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                                if (renderer == null) {
                                    renderer = new GooglyEyeItemRenderer();
                                }
                                return renderer;
                            }
                        });
            }
        };
    }
}
