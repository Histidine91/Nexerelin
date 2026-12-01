package com.fs.starfarer.api.impl.campaign.rulecmd.newgame;

import com.fs.starfarer.api.campaign.InteractionDialogAPI;
import com.fs.starfarer.api.campaign.rules.MemKeys;
import com.fs.starfarer.api.campaign.rules.MemoryAPI;
import com.fs.starfarer.api.impl.campaign.rulecmd.BaseCommandPlugin;
import com.fs.starfarer.api.impl.campaign.rulecmd.newgame.survival.SurvivalStartFleetDelegate;
import com.fs.starfarer.api.impl.campaign.rulecmd.newgame.survival.SurvivalStartFleetPanelHandler;
import com.fs.starfarer.api.impl.campaign.rulecmd.newgame.survival.SurvivalStartFleetPanelHandlerImpl;
import com.fs.starfarer.api.util.Misc.Token;
import exerelin.campaign.PlayerFactionStore;
import exerelin.utilities.NexConfig;
import exerelin.utilities.NexUtils;
import lombok.extern.log4j.Log4j;

import java.util.List;
import java.util.Map;

@Log4j
public class Nex_NGCSurvivalStartFleet extends BaseCommandPlugin {
	
	@Override
	public boolean execute(String ruleId, InteractionDialogAPI dialog, List<Token> params, Map<String, MemoryAPI> memoryMap) {
		createDialog(dialog, memoryMap, PlayerFactionStore.getPlayerFactionIdNGC(), memoryMap.get(MemKeys.LOCAL).getBoolean("$extendedMode"));
		return true;
	}

    public static void createDialog(InteractionDialogAPI dialog, Map<String, MemoryAPI> memoryMap, String factionId, boolean isSurvival) {

		String handlerClass = NexConfig.getFactionConfig(PlayerFactionStore.getPlayerFactionIdNGC()).survivalStartPanelHandlerClass;
		if (handlerClass == null) handlerClass = SurvivalStartFleetPanelHandlerImpl.class.getName();

        SurvivalStartFleetPanelHandler handler = (SurvivalStartFleetPanelHandler)NexUtils.instantiateClassByName(handlerClass);
	    SurvivalStartFleetDelegate delegate = new SurvivalStartFleetDelegate();
		delegate.init(dialog, factionId, memoryMap, handler, isSurvival);

        dialog.showCustomDialog(SurvivalStartFleetDelegate.PANEL_WIDTH, SurvivalStartFleetDelegate.PANEL_HEIGHT, delegate);
    }


}
