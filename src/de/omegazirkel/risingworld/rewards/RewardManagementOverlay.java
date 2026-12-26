package de.omegazirkel.risingworld.rewards;

import java.io.IOException;
import java.util.Arrays;
import java.util.Comparator;

import de.omegazirkel.risingworld.Rewards;
import de.omegazirkel.risingworld.OZTools;
import de.omegazirkel.risingworld.tools.I18n;
import de.omegazirkel.risingworld.tools.ui.AdvancedButton;
import de.omegazirkel.risingworld.tools.ui.AdvancedButtonFactory;
import de.omegazirkel.risingworld.tools.ui.BasePluginOverlay;
import de.omegazirkel.risingworld.tools.ui.table.TableCell;
import de.omegazirkel.risingworld.tools.ui.table.TableRow;
import de.omegazirkel.risingworld.tools.ui.table.TableScrollView;
import net.risingworld.api.definitions.Definitions;
import net.risingworld.api.definitions.Npcs;
import net.risingworld.api.objects.Player;
import net.risingworld.api.ui.UILabel;
import net.risingworld.api.ui.UITarget;
import net.risingworld.api.ui.style.Pivot;

public final class RewardManagementOverlay extends BasePluginOverlay {
    private final Rewards plugin;

    public RewardManagementOverlay(Rewards plugin, Player player) {
        super(player, p -> { });
        this.plugin = plugin;
        rebuild();
    }

    @Override protected I18n t() { return Rewards.i18n(); }
    @Override protected String titleText() { return t().get("tc.rewards.manage.title", uiPlayer); }
    @Override protected String descriptionText() { return t().get("tc.rewards.manage.description", uiPlayer); }
    @Override protected String legendText() { return ""; }

    @Override protected void rebuild() {
        super.rebuild();
        TableScrollView table = new TableScrollView(Arrays.asList(
                t().get("tc.rewards.manage.name", uiPlayer),
                t().get("tc.rewards.manage.id", uiPlayer),
                t().get("tc.rewards.manage.reward", uiPlayer),
                t().get("tc.rewards.manage.currency", uiPlayer),
                t().get("tc.rewards.manage.action", uiPlayer)),
                Arrays.asList(34f, 10f, 14f, 31f, 11f));
        table.setScrollBodyHeight(390f);
        Npcs.NpcDefinition[] definitions = Definitions.getAllNpcDefinitions();
        if (definitions != null) Arrays.stream(definitions).filter(value -> value != null)
                .sorted(Comparator.comparingInt(value -> value.id)).forEach(value -> {
                    String name = value.getLocalizedName(uiPlayer.getLanguage());
                    if (name == null || name.isBlank()) name = value.name;
                    UILabel nameLabel = new UILabel(name == null ? "#" + value.id : name);
                    UILabel idLabel = new UILabel(Short.toString(value.id));
                    UILabel rewardLabel = new UILabel(Long.toString(Rewards.killRewardCatalog().reward(value.id)));
                    AdvancedButton edit = AdvancedButtonFactory.defaultButton("✎", event -> edit(value));
                    edit.setTextTooltip(t().get("tc.tooltip.edit_reward", uiPlayer));
                    edit.setPivot(Pivot.UpperLeft);
                    edit.setSize(38, 25, false);
                    table.addRow(new TableRow(Arrays.asList(new TableCell(nameLabel, 34f),
                            new TableCell(idLabel, 10f), new TableCell(rewardLabel, 14f),
                            currencyCell(value), new TableCell(edit, 11f))));
                });
        body.addChild(table);
    }

    private TableCell currencyCell(Npcs.NpcDefinition definition) {
        String code = Rewards.killRewardCatalog().currency(definition.id);
        String label = code.isBlank() ? t().get("tc.rewards.manage.default", uiPlayer) : code;
        AdvancedButton button = AdvancedButtonFactory.defaultButton(label, event -> selectCurrency(definition.id, code));
        button.setTextTooltip(t().get("tc.rewards.manage.change", uiPlayer));
        button.setPivot(Pivot.UpperLeft);
        button.setSize(95, 25, true);
        button.style.height.set(25, net.risingworld.api.ui.style.Unit.Pixel);
        return new TableCell(button, 31f);
    }

    private void selectCurrency(int id, String current) {
        if (!uiPlayer.isAdmin()) return;
        var wallet = new de.omegazirkel.risingworld.tools.bridge.WalletBridge(plugin);
        boolean opened = wallet.selectCurrency(uiPlayer, current, true, code -> {
            if (!uiPlayer.isConnected() || !uiPlayer.isAdmin() || Rewards.killRewardCatalog() == null) return;
            if (code == null || wallet.resolveCurrency(code) == null) {
                uiPlayer.sendTextMessage(t().get("tc.rewards.manage.unavailable", uiPlayer));
                return;
            }
            try {
                Rewards.killRewardCatalog().setCurrency(id, code);
                rebuild();
            } catch (IOException ex) {
                uiPlayer.sendTextMessage(t().get("tc.rewards.manage.invalid", uiPlayer));
            }
        }, () -> {});
        if (!opened) uiPlayer.sendTextMessage(t().get("tc.rewards.manage.unavailable", uiPlayer));
    }

    private void edit(Npcs.NpcDefinition definition) {
        if (!uiPlayer.isAdmin() || Rewards.killRewardCatalog() == null) return;
        uiPlayer.removeUIElement(this);
        uiPlayer.closeAllActiveUIWindows();
        OZTools.runAfterModalClose(uiPlayer, () -> uiPlayer.showInputMessageBox(t().get("tc.rewards.manage.title", uiPlayer),
                t().get("tc.rewards.manage.prompt", uiPlayer),
                Long.toString(Rewards.killRewardCatalog().reward(definition.id)), answer -> plugin.enqueue(() -> {
                    if (!uiPlayer.isConnected() || !uiPlayer.isAdmin()) return;
                    if (answer != null) {
                        try {
                            Rewards.killRewardCatalog().set(definition.id, Long.parseLong(answer.trim()));
                        } catch (NumberFormatException | IOException ex) {
                            uiPlayer.sendTextMessage(t().get("tc.rewards.manage.invalid", uiPlayer));
                        }
                    }
                    rebuild();
                    uiPlayer.addUIElement(this, UITarget.Modal);
                })));
    }
}
