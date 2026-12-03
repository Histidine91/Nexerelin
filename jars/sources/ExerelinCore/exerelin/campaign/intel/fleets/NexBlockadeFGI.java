package exerelin.campaign.intel.fleets;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CampaignFleetAPI;
import com.fs.starfarer.api.campaign.CoreUITabId;
import com.fs.starfarer.api.impl.campaign.intel.group.BlockadeFGI;
import com.fs.starfarer.api.impl.campaign.intel.group.FGBlockadeAction;
import com.fs.starfarer.api.ui.IntelUIAPI;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.Misc;
import exerelin.campaign.ai.StrategicAI;
import exerelin.campaign.ai.action.StrategicAction;
import exerelin.campaign.ai.action.StrategicActionDelegate;
import lombok.Getter;
import lombok.Setter;

public class NexBlockadeFGI extends BlockadeFGI {

    @Getter @Setter protected StrategicAction strategicAction;
    @Getter protected BlockadeWrapperIntel wrapper;

    public NexBlockadeFGI(GenericRaidParams params, FGBlockadeAction.FGBlockadeParams blockadeParams, BlockadeWrapperIntel wrapper) {
        super(params, blockadeParams);
        this.wrapper = wrapper;
    }

    public void endWrapperBasedOnOwnOutcome() {
        OffensiveFleetIntel.OffensiveOutcome outcome = OffensiveFleetIntel.OffensiveOutcome.OTHER;
        if (this.isSucceeded()) outcome = OffensiveFleetIntel.OffensiveOutcome.SUCCESS;
        else if (this.failedButNotDefeated) outcome = OffensiveFleetIntel.OffensiveOutcome.FAIL;
        else if (this.isFailed()) outcome = OffensiveFleetIntel.OffensiveOutcome.TASK_FORCE_DEFEATED;
        wrapper.reportOutcome(outcome);
        wrapper.endAfterDelay();
    }

    @Override
    protected void periodicUpdate() {
        if (Misc.getMarketsInLocation(getTargetSystem(), blockadeParams.targetFaction).isEmpty()) {
            setFailedButNotDefeated(true);
            abort();
        }
    }

    @Override
    protected void configureFleet(int size, CampaignFleetAPI fleet) {
        super.configureFleet(size, fleet);
        fleet.getMemoryWithoutUpdate().set(OffensiveFleetIntel.MEM_KEY_OFFENSIVE_TARGET_MARKET, this.wrapper.target);
    }

    @Override
    public void createSmallDescription(TooltipMakerAPI info, float width, float height) {
        super.createSmallDescription(info, width, height);
        addStrategicActionInfo(info, width);
    }

    protected void addStrategicActionInfo(TooltipMakerAPI info, float width) {
        if (strategicAction == null) return;
        info.addPara(StrategicAI.getString("intelPara_actionDelegateDesc"), 10, Misc.getHighlightColor(), strategicAction.getConcern().getName());
        info.addButton(StrategicAI.getString("btnGoIntel"), StrategicActionDelegate.BUTTON_GO_INTEL, width, 24, 3);
    }

    @Override
    public void buttonPressConfirmed(Object buttonId, IntelUIAPI ui) {
        if (buttonId == StrategicActionDelegate.BUTTON_GO_INTEL && strategicAction != null) {
            Global.getSector().getCampaignUI().showCoreUITab(CoreUITabId.INTEL, strategicAction.getAI());
            return;
        }
        super.buttonPressConfirmed(buttonId, ui);
    }

    @Override
    public void finish(boolean isAbort) {
        super.finish(isAbort);

        if (wrapper != null) {
            wrapper.refundInvasionAndFleetPoints();
            endWrapperBasedOnOwnOutcome();
        }
    }
}
