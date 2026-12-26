/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.ui.bedrock.form;

import eu.snk.api.ui.bedrock.handler.UIHandler;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.geysermc.cumulus.CustomForm;
import org.geysermc.cumulus.SimpleForm;
import org.geysermc.cumulus.util.FormBuilder;

/**
 * Base of the forms shown to the Bedrock players.
 *
 * @param <T> type of the Cumulus builder
 */
public abstract class BedrockForm<T> implements BedrockBuilder<T> {
    final BedrockBuilderType bedrockBuilderType;
    final String title;

    /**
     * Create a form with the name of the server as title.
     *
     * @param bedrockBuilderType kind of form
     */
    public BedrockForm(BedrockBuilderType bedrockBuilderType) {
        this.bedrockBuilderType = bedrockBuilderType;
        this.title = "SNK France";
    }

    /**
     * Create a form.
     *
     * @param bedrockBuilderType kind of form
     * @param title text displayed at the top
     */
    public BedrockForm(BedrockBuilderType bedrockBuilderType, String title) {
        this.bedrockBuilderType = bedrockBuilderType;
        this.title = title;
    }

    @Override
    public void openForm(JavaPlugin plugin, Player player) {
        T t = null;

        switch (bedrockBuilderType) {
            case CUSTOM:
                t = (T) CustomForm.builder().title(title);
                break;
            case SIMPLE:
                t = (T) SimpleForm.builder().title(title);
                break;
        }

        this.buildForm(t);

        UIHandler.showToPlayer(plugin, ((FormBuilder) t).build(), player);
    }

    /** {@return the kind of form} */
    public BedrockBuilderType getBedrockBuilderType() {
        return bedrockBuilderType;
    }

    /** {@return the text displayed at the top} */
    public String getTitle() {
        return title;
    }

    /** Kinds of forms. */
    public enum BedrockBuilderType {

        /** Text with buttons. */
        SIMPLE,
        /** Text fields, lists, switches and sliders. */
        CUSTOM

    }
}
