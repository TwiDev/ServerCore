/*
 * Copyright (c) 2024. PREZIUSO Matteo - All Rights Reserved
 * Unauthorized copying or modification of this file, via any medium is strictly prohibited
 * Proprietary and confidential
 * Written by PREZIUSO Matteo, prezmatteo@gmail.com
 */

package eu.snk.api.ui.bedrock.handler;

import eu.snk.api.ui.bedrock.callback.UICallback;
import eu.snk.api.ui.bedrock.elements.UIElement;
import eu.snk.api.ui.bedrock.elements.components.InputComponent;
import eu.snk.api.ui.bedrock.elements.components.SimpleButtonComponent;
import eu.snk.api.ui.bedrock.elements.components.SliderComponent;
import org.bukkit.Bukkit;
import org.geysermc.cumulus.Form;
import org.geysermc.cumulus.SimpleForm;
import org.geysermc.cumulus.component.ButtonComponent;
import org.geysermc.cumulus.response.CustomFormResponse;

class UIHandlerTest {
    public UIHandlerTest() {}

    public static SimpleForm.Builder getForm1() {
        return UIHandler.getSimpleWindows("test button", "Hey click on a button", new UICallback() {
            @Override
            public void onButtonClick(ButtonComponent button) {
                if (button.getText().equals("Sell")) {}
            }
        }, new SimpleButtonComponent("Sell"), new SimpleButtonComponent("Buy"));
    }

    public static Form getForm2() {
        return UIHandler.getCustomOptionsWindows("Test", "Hey this a form",
                new UICallback() {
                    @Override
                    public boolean onButtonClick(CustomFormResponse response) {
                        if (response.getInput(0).equalsIgnoreCase("TwiDev")) {
                            Bukkit.broadcastMessage("Test");
                        }

                        return true;
                    }
                },
                new UIElement<>(InputComponent.class).setName("Name").builder().setPlaceholder("Your name"),
                new UIElement<>(SliderComponent.class).setName("Year old").builder().setMin(0).setMax(99).setBase(18));
    }
}
