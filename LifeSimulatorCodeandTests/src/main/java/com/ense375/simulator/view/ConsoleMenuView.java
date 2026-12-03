package com.ense375.simulator.view;

import com.ense375.simulator.model.Clan;
import com.ense375.simulator.model.EventChoice;
import com.ense375.simulator.model.LifeEvent;
import com.ense375.simulator.model.PlayerState;
import com.ense375.simulator.model.Territory;

import java.util.List;
import java.util.Scanner;

/**
 * View layer responsible strictly for text-and-menu rendering and reading CLI selections.
 * Contains zero game-state mutation logic (MVC separation).
 */
public class ConsoleMenuView {
    private final Scanner scanner;

    public ConsoleMenuView(Scanner scanner) {
        this.scanner = scanner;
    }

    public void displayBanner() {
        System.out.println("============================================================");
        System.out.println("                LIFE AND TERRITORY SIMULATOR                ");
        System.out.println("============================================================");
    }

    public String promptStewardName() {
        System.out.print("Enter your Steward's name: ");
        String input = scanner.nextLine().trim();
        return input.isEmpty() ? "Keta" : input;
    }

    public Clan promptClan() {
        Clan[] clans = Clan.values();
        System.out.println("\nSelect your Clan:");
        for (int i = 0; i < clans.length; i++) {
            Clan c = clans[i];
            System.out.printf("  %d. %s (Gold: %d | Energy: %d | Rep: %d | Unrest: %d)%n",
                    i + 1, c.getDisplayName(), c.getInitialTreasury(),
                    c.getInitialEnergy(), c.getInitialReputation(), c.getInitialUnrest());
        }
        int idx = readIntInRange("Choice [1-" + clans.length + "]: ", 1, clans.length) - 1;
        return clans[idx];
    }

    public Territory promptTerritory() {
        Territory[] territories = Territory.values();
        System.out.println("\nSelect your Starting Territory:");
        for (int i = 0; i < territories.length; i++) {
            Territory t = territories[i];
            System.out.printf("  %d. %s (Yield Bonus: +%d | Risk Mod: +%d)%n",
                    i + 1, t.getDisplayName(), t.getHarvestYieldBonus(), t.getBaseRiskModifier());
        }
        int idx = readIntInRange("Choice [1-" + territories.length + "]: ", 1, territories.length) - 1;
        return territories[idx];
    }

    public void displayStatus(PlayerState state) {
        System.out.println("\n------------------------------------------------------------");
        System.out.printf("Steward: %s | Clan: %s | Territory: %s | Stage: %s%n",
                state.getStewardName(), state.getClan().getDisplayName(),
                state.getTerritory().getDisplayName(), state.getStage());
        System.out.printf("Age: %d (Year %d) | Gold: %d | Energy: %d/100 | Rep: %d/100 | Unrest: %d/100%n",
                state.getAge(), state.getTurn(), state.getTreasury(),
                state.getEnergy(), state.getReputation(), state.getUnrest());
        System.out.println("------------------------------------------------------------");
    }

    public int promptAnnualAction() {
        System.out.println("Annual Stewardship Action:");
        System.out.println("  1. Collect Territory Taxes (+Gold, -Energy, +Unrest)");
        System.out.println("  2. Host Civic Aid (-30 Gold, +Rep, -Unrest)");
        System.out.println("  3. Rest & Sanctuary Meditation (-5 Gold, +25 Energy, -Unrest)");
        System.out.println("  4. High Council Diplomacy (-15 Gold, -15 Energy, +10 Rep)");
        return readIntInRange("Select Action [1-4]: ", 1, 4);
    }

    public boolean promptBonusEffort() {
        System.out.print("Commit overtime effort to this action? (y/n): ");
        String ans = scanner.nextLine().trim().toLowerCase();
        return ans.startsWith("y");
    }

    public int promptEventChoice(LifeEvent event) {
        System.out.println("\n[ANNUAL CHRONICLE EVENT] " + event.getTitle());
        System.out.println(event.getDescription());
        List<EventChoice> choices = event.getChoices();
        for (int i = 0; i < choices.size(); i++) {
            EventChoice c = choices.get(i);
            System.out.printf("  %d. %s (Req Gold: %d | Gold %+d, Energy %+d, Rep %+d, Unrest %+d)%n",
                    i + 1, c.getLabel(), c.getMinTreasuryRequired(),
                    c.getTreasuryDelta(), c.getEnergyDelta(), c.getReputationDelta(), c.getUnrestDelta());
        }
        return readIntInRange("Select Decision [1-" + choices.size() + "]: ", 1, choices.size()) - 1;
    }

    public void displayMessage(String msg) {
        System.out.println(">> " + msg);
    }

    public void displayGameOver(PlayerState state) {
        System.out.println("\n============================================================");
        System.out.println("   SIMULATION CONCLUDED — FINAL STAGE: " + state.getStage());
        System.out.printf("   Steward %s of Clan %s reached Age %d with %d Gold.%n",
                state.getStewardName(), state.getClan().getDisplayName(),
                state.getAge(), state.getTreasury());
        System.out.println("============================================================");
    }

    private int readIntInRange(String prompt, int min, int max) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                int val = Integer.parseInt(line);
                if (val >= min && val <= max) {
                    return val;
                }
            } catch (NumberFormatException ignored) {
            }
            System.out.printf("Please enter a valid number between %d and %d.%n", min, max);
        }
    }
}
