package com.fs.starfarer.api.impl.campaign.rulecmd.newgame.survival;

import com.fs.starfarer.api.Global;
import com.fs.starfarer.api.campaign.CustomDialogDelegate;
import com.fs.starfarer.api.fleet.FleetMemberAPI;
import com.fs.starfarer.api.fleet.FleetMemberType;
import com.fs.starfarer.api.impl.campaign.ids.Factions;
import com.fs.starfarer.api.impl.campaign.ids.HullMods;
import com.fs.starfarer.api.ui.Alignment;
import com.fs.starfarer.api.ui.ButtonAPI;
import com.fs.starfarer.api.ui.CustomPanelAPI;
import com.fs.starfarer.api.ui.TooltipMakerAPI;
import com.fs.starfarer.api.util.Misc;
import com.fs.starfarer.api.util.Pair;
import com.fs.starfarer.api.util.WeightedRandomPicker;
import exerelin.campaign.ExerelinSetupData;
import exerelin.campaign.ui.CustomPanelPluginWithInput;
import exerelin.campaign.ui.InteractionDialogCustomPanelPlugin;
import exerelin.utilities.NexUtilsGUI;
import exerelin.utilities.StringHelper;
import lombok.Getter;
import lombok.Setter;
import org.magiclib.util.MagicTxt;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * A basic vanilla-like set of starting ships.
 */
public class SurvivalStartFleetPanelHandlerImpl implements SurvivalStartFleetPanelHandler {

	public static final int HEADER_HEIGHT = 24;
	public static final int ROW_HEIGHT = 96;
	public static final int CHECKBOX_HEIGHT = 64;
	protected int fleetType = 0;
	protected List<CustomPanelPluginWithInput.RadioButtonEntry> buttonEntries = new ArrayList<>();
	@Getter	@Setter protected SurvivalStartFleetDelegate delegate;

	@Override
	public void showOptions(CustomPanelAPI panel, CustomDialogDelegate.CustomDialogCallback callback) {
		float rowPad = 10, pad = 3;
		float height = panel.getHeight() - pad;
		TooltipMakerAPI scroll = panel.createUIElement(panel.getWidth(), height, true);

		addHeaderRow(panel, scroll, rowPad);
		for (int i=0; i<getNumTypes(); i++) {
			addRow(panel, scroll, i, rowPad);
		}
		panel.addUIElement(scroll).inTL(0, 0);
	}

	public int getNumTypes() {
		return 3;
	}

	public void addHeaderRow(CustomPanelAPI outer, TooltipMakerAPI scroll, float rowPad) {
		float width = outer.getWidth();
		float pad = 3;
		CustomPanelAPI rowPanel = outer.createCustomPanel(width, HEADER_HEIGHT, null);

		TooltipMakerAPI header1TT = rowPanel.createUIElement(width * 0.4f + CHECKBOX_HEIGHT + pad*2, HEADER_HEIGHT, false);
		header1TT.addSectionHeading(getString("survivalFleetHeader1"), Alignment.MID, pad);
		rowPanel.addUIElement(header1TT).inTL(0, 0);

		float shipsWidth = width * 0.6f - ROW_HEIGHT - pad*2;
		TooltipMakerAPI header2TT = rowPanel.createUIElement(shipsWidth, HEADER_HEIGHT, false);
		header2TT.addSectionHeading(getString("survivalFleetHeader2"), Alignment.MID, pad);
		rowPanel.addUIElement(header2TT).rightOfTop(header1TT, pad);

		scroll.addCustom(rowPanel, rowPad);
	}

	public void addRow(CustomPanelAPI outer, TooltipMakerAPI scroll, int index, float rowPad) {
		float width = outer.getWidth();
		float pad = 3;

		CustomPanelPluginWithInput input = new CustomPanelPluginWithInput() {};
		if (delegate.getCustomPanelPlugin() instanceof InteractionDialogCustomPanelPlugin idcpp) {
			input.setButtonPressHandler(idcpp);
		}
		CustomPanelAPI rowPanel = outer.createCustomPanel(width, ROW_HEIGHT, input);
		String buttonId = "startFleet_" + index;

		TooltipMakerAPI buttonTT = rowPanel.createUIElement(CHECKBOX_HEIGHT, CHECKBOX_HEIGHT, false);
		ButtonAPI button = buttonTT.addCheckbox(CHECKBOX_HEIGHT, CHECKBOX_HEIGHT, null, buttonId, ButtonAPI.UICheckboxSize.LARGE, 0);
		rowPanel.addUIElement(buttonTT).inTL(0, 0);
		
		CustomPanelPluginWithInput.RadioButtonEntry buttonEntry = new CustomPanelPluginWithInput.RadioButtonEntry(button, buttonId, buttonEntries) {
			@Override
			public void onToggleImpl() {
				fleetType = index;
			}
		};
		input.addButton(buttonEntry);
		buttonEntries.add(buttonEntry);
		if (index == 0) button.setChecked(true);

		TooltipMakerAPI textTT = rowPanel.createUIElement(width * 0.4f, ROW_HEIGHT, false);
		textTT.addPara(getOptionName(index), Misc.getHighlightColor(), pad);
		MagicTxt.addPara(textTT, getOptionDesc(index), pad, Misc.getTextColor(), Misc.getHighlightColor());
		rowPanel.addUIElement(textTT).rightOfTop(buttonTT, pad);

		float shipsWidth = width * 0.6f - ROW_HEIGHT - pad*2;
		TooltipMakerAPI shipsTT = rowPanel.createUIElement(shipsWidth, ROW_HEIGHT, false);
		NexUtilsGUI.addShipList(shipsTT, shipsWidth, getShipsToPreview(index), ROW_HEIGHT/2, 0);
		rowPanel.addUIElement(shipsTT).rightOfTop(textTT, pad);

		scroll.addCustom(rowPanel, rowPad);
	}

	protected String getOptionName(int index) {
		String nameId = String.format("survivalFleet%sName", index+1);
		return getString(nameId);
	}

	protected String getOptionDesc(int index) {
		String descId = String.format("survivalFleet%sDesc", index+1);
		return getString(descId);
	}

	protected List<FleetMemberAPI> getShipsToPreview(int index) {
		List<FleetMemberAPI> results = new ArrayList<>();
		switch (index) {
			case 0:
				results.addAll(variantPickerToFleetMemberList(getStandardShips()));
				results.addAll(variantPickerToFleetMemberList(getBadShips()));
				results.addAll(variantPickerToFleetMemberList(getBonusShipsWithOfficer()));
				results.addAll(variantPickerToFleetMemberList(getBonusShipsIfBadFlagship()));
				return results;
			case 1:
				return variantPickerToFleetMemberList(getGoodShips());
			case 2:
				return variantPickerToFleetMemberList(getSuperShips());
		}
		return results;
	}

	protected List<FleetMemberAPI> variantPickerToFleetMemberList(WeightedRandomPicker<String> picker) {
		return picker.getItems().stream().map(it -> Global.getFactory().createFleetMember(FleetMemberType.SHIP, it)).toList();
	}

	@Override
	public void confirm() {
		SurvivalStartFleetPanelHandler.super.confirm();

		List<String> variants = delegate.getVariantIds();
		boolean addOfficer = false;
		SurvivalNGInflateData data = new SurvivalNGInflateData();
		ExerelinSetupData.getInstance().numStartingOfficers = 0;
		ExerelinSetupData.getInstance().data.put(ExerelinSetupData.SetupDataConstants.DATA_KEY_SURVIVAL_INFLATE, data);

		switch (fleetType) {
			case 0:
				WeightedRandomPicker<String> flag = new WeightedRandomPicker<>();
				flag.addAll(getStandardShips());
				WeightedRandomPicker<String> bad = getBadShips();
				flag.addAll(bad);

				String pick = flag.pickAndRemove();
				boolean worseFlagship = bad.getItems().contains(pick);
				variants.add(pick);

				addOfficer = Math.random() < 0.5f;

				// either an officer with a ship from this 2nd set, or no officer but a ship from the original set
				if (addOfficer) {
					variants.add(getBonusShipsWithOfficer().pickAndRemove());
					ExerelinSetupData.getInstance().numStartingOfficers = 1;
				} else {
					variants.add(flag.pickAndRemove());
				}
				if (worseFlagship) {
					variants.add(getBonusShipsIfBadFlagship().pickAndRemove());
				}
				break;
			case 1:
				variants.add(getGoodShips().pickAndRemove());
				data.qualityMod += 0.4f;
				break;
			case 2:
				String variantId = getSuperShips().pickAndRemove();
				variants.add(variantId);
				Pair<String, List<String>> thisDmods = new Pair<>();
				thisDmods.one = variantId;
				thisDmods.two = new ArrayList<>(Arrays.asList(HullMods.COMP_HULL, HullMods.FAULTY_GRID, HullMods.FAULTY_AUTO,
						HullMods.DEGRADED_SHIELDS, HullMods.DEGRADED_ENGINES, HullMods.GLITCHED_SENSORS, HullMods.FRAGILE_SUBSYSTEMS));
				data.dModsByVariant.add(thisDmods);
				break;
		}
	}

	protected WeightedRandomPicker<String> getSuperShips() {
		WeightedRandomPicker<String> picker = new WeightedRandomPicker<String>();
		picker.add("hyperion_Starting");
		return picker;
	}
	protected WeightedRandomPicker<String> getGoodShips() {
		WeightedRandomPicker<String> picker = new WeightedRandomPicker<String>();
		picker.add("shrike_Attack");
		picker.add("scarab_Starting");
		picker.add("tempest_Starting");
		picker.add("shade_Assault");
		return picker;
	}

	protected WeightedRandomPicker<String> getStandardShips() {
		WeightedRandomPicker<String> picker = new WeightedRandomPicker<String>();
		picker.add("wolf_Starting");
		picker.add("lasher_Starting");
		picker.add("centurion_Starting");
		picker.add("brawler_Starting");
		return picker;
	}

	protected WeightedRandomPicker<String> getBadShips() {
		WeightedRandomPicker<String> picker = new WeightedRandomPicker<String>();
		picker.add("wayfarer_Starting");
		picker.add("vigilance_Starting");
		picker.add("vanguard_Attack");
		return picker;
	}

	protected WeightedRandomPicker<String> getBonusShipsWithOfficer() {
		WeightedRandomPicker<String> picker = new WeightedRandomPicker<String>();
		picker.add("shepherd_Starting");
		picker.add("gremlin_Strike");
		picker.add("kite_Starting");
		picker.add("hound_Starting");
		picker.add("cerberus_Starting");
		return picker;
	}

	protected WeightedRandomPicker<String> getBonusShipsIfBadFlagship() {
		WeightedRandomPicker<String> picker = new WeightedRandomPicker<String>();
		picker.add("mudskipper_Standard");
		picker.add("hermes_Standard");
		picker.add("mercury_Standard");
		picker.add("mudskipper2_Starting");
		return picker;
	}

	protected static String getString(String id) {
		return StringHelper.getString("exerelin_ngc", id);
	}

	public static class SurvivalNGInflateData {
		/**
		 * If non-empty, the other values are not used.
		 */
		public List<Pair<String, List<String>>> dModsByVariant = new ArrayList<>();
		public float qualityMod = 0;
		public Integer maxTier = 0;
		public String factionId = Factions.INDEPENDENT;
	}
}
