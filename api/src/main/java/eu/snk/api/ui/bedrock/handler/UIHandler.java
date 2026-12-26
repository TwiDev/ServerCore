/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.ui.bedrock.handler;

import eu.snk.api.ui.bedrock.callback.UICallback;
import eu.snk.api.ui.bedrock.elements.components.DropDownComponent;
import eu.snk.api.ui.bedrock.elements.components.InputComponent;
import eu.snk.api.ui.bedrock.elements.components.SimpleButtonComponent;
import eu.snk.api.ui.bedrock.elements.components.SliderComponent;
import eu.snk.api.ui.bedrock.elements.components.ToggleComponent;
import org.bukkit.Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.plugin.java.JavaPlugin;
import org.geysermc.cumulus.CustomForm;
import org.geysermc.cumulus.Form;
import org.geysermc.cumulus.SimpleForm;
import org.geysermc.cumulus.component.LabelComponent;
import org.geysermc.cumulus.response.CustomFormResponse;
import org.geysermc.cumulus.response.SimpleFormResponse;
import org.geysermc.floodgate.api.FloodgateApi;

import java.util.Arrays;

/** Creates the forms shown to the Bedrock players, who cannot use every inventory. */
public final class UIHandler {
    private UIHandler() {}

    /**
     * Show a basic form window with a message.
     *
     * @param message message to display
     * @param title text displayed at the top
     * @return the form
     */
    public static Form getMessageWindow(String message, String title) {
        return CustomForm.builder().title(title).component(LabelComponent.of(message)).build();
    }

    /**
     *
     * Show a custom form with input.
     *
     * @param title the title of the form
     * @param content the message to display
     * @param uiCallback the callback when a player submit the form
     * @param uiButtons the list of component in the form
     * @return a {@link Form} object
     */
    public static Form getCustomOptionsWindows(String title, String content, UICallback uiCallback, UIComponent... uiButtons) {
        CustomForm.Builder window = CustomForm.builder().title(title).label(content);

        Arrays.asList(uiButtons).forEach(uiComponent -> {
            switch (uiComponent.getUiElementType()) {
                case SLIDER:
                    SliderComponent sliderComponent = (SliderComponent) uiComponent;

                    window.slider(sliderComponent.getName(), sliderComponent.getMin(), sliderComponent.getMax(),
                            sliderComponent.getInterval(), sliderComponent.getBase());

                    break;

                case INPUT:
                    InputComponent inputComponent = (InputComponent) uiComponent;

                    window.input(inputComponent.getName(), inputComponent.getPlaceholder(), inputComponent.getDefaultText());

                    break;

                case TOGGLE:
                    ToggleComponent toggleComponent = (ToggleComponent) uiComponent;

                    window.toggle(toggleComponent.getName(), toggleComponent.isToggle());
                    break;

                case DROPDOWN:
                    DropDownComponent dropDownComponent = (DropDownComponent) uiComponent;

                    window.dropdown(dropDownComponent.getName(), dropDownComponent.getOptions());

                    break;
            }
        });

        window.responseHandler((form, s) -> {
            CustomFormResponse response = form.parseResponse(s);

            if (!response.isCorrect()) {
                return;
            }

            if (uiCallback != null) {
                uiCallback.onButtonClick(response);
            }
        });

        return window.build();
    }

    /**
     *
     * Show a custom form with input.
     *
     * @param title the title of the form
     * @param content the message to display
     * @param uiButtons the list of component in the form
     * @return a {@link Form} object
     */
    public static Form getCustomOptionsWindows(String title, String content, UIComponent... uiButtons) {
        return getCustomOptionsWindows(title, content, null, uiButtons);
    }

    /**
     *
     * Show a simple form with button and text content.
     *
     * @param title the title of the form
     * @param content the content to display
     * @param uiCallback the callback when a player click on a form button
     * @param buttonComponents the list of button in the form
     * @return a {@link Form} object
     */
    public static SimpleForm.Builder getSimpleWindows(
            String title, String content, UICallback uiCallback, SimpleButtonComponent... buttonComponents) {
        SimpleForm.Builder window = SimpleForm.builder().title(title).content(content);

        Arrays.asList(buttonComponents).forEach(buttonComponent -> {
            if (buttonComponent.getFormImage() != null)
                window.button(buttonComponent.getName(), buttonComponent.getFormImage());
            else
                window.button(buttonComponent.getName());
        });

        window.responseHandler((simpleForm, s) -> {
            SimpleFormResponse response = simpleForm.parseResponse(s);

            if (!response.isCorrect()) {
                return;
            }

            if (uiCallback != null) {
                uiCallback.onButtonClick(response.getClickedButton());
                uiCallback.onButtonClick(response.getClickedButtonId());
            }
        });

        return window;
    }

    /**
     *
     * Show a simple form with button and text content.
     *
     * @param title the title of the form
     * @param content the content to display
     * @param buttonComponents the list of button in the form
     * @return a {@link Form} object
     */
    public static SimpleForm.Builder getSimpleWindows(String title, String content, SimpleButtonComponent... buttonComponents) {
        return getSimpleWindows(title, content, null, buttonComponents);
    }

    /**
     * Show a bedrock interface to bedrock player.
     *
     * @param plugin plugin which shows the form
     * @param form form to show
     * @param player Bedrock player
     */
    public static void showToPlayer(JavaPlugin plugin, Form form, Player player) {
        if (FloodgateApi.getInstance().isFloodgatePlayer(player.getUniqueId())) {
            Bukkit.getScheduler().runTaskLater(plugin, () -> FloodgateApi.getInstance().getPlayer(player.getUniqueId()).sendForm(form), 20);
        }
    }
}
