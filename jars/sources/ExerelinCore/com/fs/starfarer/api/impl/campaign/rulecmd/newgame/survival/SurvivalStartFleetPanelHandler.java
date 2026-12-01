package com.fs.starfarer.api.impl.campaign.rulecmd.newgame.survival;

import com.fs.starfarer.api.campaign.CustomDialogDelegate;
import com.fs.starfarer.api.ui.CustomPanelAPI;

public interface SurvivalStartFleetPanelHandler {

	/**
	 * List the starting options and provide buttons for the player to select them.
	 * @param panel
	 * @param callback
	 */
	void showOptions(CustomPanelAPI panel, CustomDialogDelegate.CustomDialogCallback callback);
	void setDelegate(SurvivalStartFleetDelegate delegate);
	SurvivalStartFleetDelegate getDelegate();

	default void confirm() {

	}

	default void cancel() {

	}
}
