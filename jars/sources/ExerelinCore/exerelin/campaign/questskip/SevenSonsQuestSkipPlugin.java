package exerelin.campaign.questskip;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CargoAPI;
import com.fs.starfarer.api.characters.PersonAPI;
import com.fs.starfarer.api.impl.campaign.ids.Commodities;
import com.fs.starfarer.api.impl.campaign.ids.Missions;
import com.fs.starfarer.api.impl.campaign.ids.People;
import com.fs.starfarer.api.impl.campaign.missions.askonia.SDSevenSons;
import exerelin.campaign.ExerelinSetupData;

public class SevenSonsQuestSkipPlugin extends BaseQuestSkipPlugin {

    @Override
    public void onNewGameAfterTimePass() {
        if (!ExerelinSetupData.getInstance().corvusMode) return;

        SDSevenSons.addLargeSons();

        PersonAPI herc = Global.getSector().getImportantPeople().getPerson(People.HERCULES);
        herc.getMemoryWithoutUpdate().set("$toldHeIsClone", true);
        herc.getRelToPlayer().setRel(0.21f);

        PersonAPI gallu  = Global.getSector().getImportantPeople().getPerson(People.GALLU_BLANC);
        gallu.getMemoryWithoutUpdate().set("$sd7s_askedCydonia", true);
        gallu.getMemoryWithoutUpdate().set("$sd7s_askedPerseus", true);
        gallu.getMemoryWithoutUpdate().set("$sd7s_didJaccuse", true);
        gallu.getRelToPlayer().setRel(0.05f);

        PersonAPI jove = Global.getSector().getImportantPeople().getPerson(People.KO_JOVE);
        jove.getMemoryWithoutUpdate().set("$sd7s_convincedJoveToHelpWithSP", true);
        jove.getRelToPlayer().setRel(0.08f);

        PersonAPI fortuna = Global.getSector().getImportantPeople().getPerson(People.FORTUNA_KATO);
        fortuna.getMemoryWithoutUpdate().set("$didDrink", true);
        fortuna.getMemoryWithoutUpdate().set("$sd7s_drinkFortunaProvisional", true);
        fortuna.getRelToPlayer().setRel(0.01f);

        PersonAPI cydonia = Global.getSector().getImportantPeople().getPerson(People.CYDONIA);
        cydonia.getRelToPlayer().setRel(-0.25f);

        String id = Missions.SEVEN_SONS;
        makeNonStoryCritical("yesod", id);
        makeNonStoryCritical("orthrus", id);
        makeNonStoryCritical("nomios", id);
        makeNonStoryCritical("qaras", id);

        CargoAPI cargo = Global.getSector().getPlayerFleet().getCargo();
        cargo.addCommodity(Commodities.ALPHA_CORE, 1);
        cargo.addCommodity(Commodities.GAMMA_CORE, 1);
    }

    @Override
    public boolean shouldShow() {
        return ExerelinSetupData.getInstance().corvusMode;
    }

    @Override
    public void applyMemKeys() {
        if (!ExerelinSetupData.getInstance().corvusMode) return;
        super.applyMemKeys();
    }
}
