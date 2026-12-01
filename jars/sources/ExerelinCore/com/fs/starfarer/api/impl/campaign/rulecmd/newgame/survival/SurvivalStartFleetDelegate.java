package com.fs.starfarer.api.impl.campaign.rulecmd.newgame.survival;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CustomDialogDelegate;
import com.fs.starfarer.api.campaign.CustomUIPanelPlugin;
import com.fs.starfarer.api.campaign.FactionAPI;
import com.fs.starfarer.api.campaign.InteractionDialogAPI;
import com.fs.starfarer.api.campaign.rules.MemKeys;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.characters.CharacterCreationData;
import com.fs.starfarer.api.impl.campaign.rulecmd.FireBest;
import com.fs.starfarer.api.impl.campaign.rulecmd.Nex_VisualCustomPanel;
import com.fs.starfarer.api.impl.campaign.rulecmd.newgame.NGCAddStartingShipsByFleetType;
import com.fs.starfarer.api.impl.campaign.rulecmd.newgame.NGCClearStartingGear;
import com.fs.starfarer.api.ui.CustomPanelAPI;
import com.fs.starfarer.api.util.Misc;
import exerelin.campaign.ExerelinSetupData;
import exerelin.campaign.ui.InteractionDialogCustomPanelPlugin;
import exerelin.utilities.NexFactionConfig;
import exerelin.utilities.StringHelper;
import lombok.Getter;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class SurvivalStartFleetDelegate implements CustomDialogDelegate {

	public static final int PANEL_WIDTH = 1024;
	public static final int PANEL_HEIGHT = 720;

	protected InteractionDialogAPI dialog;
	protected InteractionDialogCustomPanelPlugin plugin;
	protected SurvivalStartFleetPanelHandler panelHandler;
	@Getter	List<String> variantIds;
	protected FactionAPI faction;
	protected MemoryAPI mem;
	protected Map<String, MemoryAPI> memoryMap;
	protected CustomPanelAPI panel;
	protected CustomPanelAPI header;
	@Getter protected CharacterCreationData characterData;
	protected boolean isSurvival;

	public void init(InteractionDialogAPI dialog, String factionId, Map<String, MemoryAPI> memoryMap, SurvivalStartFleetPanelHandler panelHandler, boolean isSurvival) {
		this.dialog = dialog;
		faction = Global.getSector().getFaction(factionId);
		this.memoryMap = memoryMap;
		mem = memoryMap.get(MemKeys.LOCAL);
		this.isSurvival = isSurvival;
		this.panelHandler = panelHandler;
		panelHandler.setDelegate(this);

		this.variantIds = new ArrayList<>();
		this.characterData = (CharacterCreationData) memoryMap.get(MemKeys.LOCAL).get("$characterData");

		plugin = new InteractionDialogCustomPanelPlugin(0, false);
		plugin.isCheckButtonsEveryFrame = false;
	}

	@Override
	public void createCustomDialog(CustomPanelAPI panel, CustomDialogCallback callback) {
		this.panel = panel;
		this.panelHandler.showOptions(panel, callback);
	}

	@Override
	public boolean hasCancelButton() {
		return true;
	}

	@Override
	public String getConfirmText() {
		return StringHelper.getString("confirm", true);
	}

	@Override
	public String getCancelText() {
		return StringHelper.getString("cancel", true);
	}

	public void addStartingShips() {
		CharacterCreationData data = (CharacterCreationData)mem.get("$characterData");
		NGCAddStartingShipsByFleetType.generateFleetFromVariantIds(dialog, data, "SURVIVAL", variantIds);
	}

	@Override
	public void customDialogConfirm() {
		new NGCClearStartingGear().execute(null, dialog, new ArrayList<Misc.Token>(), memoryMap);

		panelHandler.confirm();
		Nex_VisualCustomPanel.clearPanel(dialog, memoryMap);
		addStartingShips();

		mem.set("$nex_lastSelectedFleetType", "SURVIVAL");
		ExerelinSetupData.getInstance().startFleetType = NexFactionConfig.StartFleetType.SURVIVAL;
		FireBest.fire(null, dialog, memoryMap, "ExerelinNGCStep4");
		FireBest.fire(null, dialog, memoryMap, "ExerelinNGCStep4Plus");
	}

	@Override
	public void customDialogCancel() {
		//cleanup();
	}

	@Override
	public CustomUIPanelPlugin getCustomPanelPlugin() {
		return plugin;
	}
}
