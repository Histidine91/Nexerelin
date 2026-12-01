package exerelin.campaign.newgame;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.Script;
import exerelin.plugins.ExerelinModPlugin;
import exerelin.utilities.NexConfig;
import exerelin.utilities.NexFactionConfig;

public class TriTachyonNewGameScript implements Script {
	@Override
	public void run() {
		if (ExerelinModPlugin.HAVE_UNDERWORLD) {
			NexFactionConfig conf = NexConfig.getFactionConfig("cabal");
			if (conf.noSyncRelations) Global.getSector().getPlayerFaction().setRelationship("cabal", -0.25f);
		}
	}
}
