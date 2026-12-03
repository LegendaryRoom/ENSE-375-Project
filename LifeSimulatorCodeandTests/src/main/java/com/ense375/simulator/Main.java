package com.ense375.simulator;

import com.ense375.simulator.controller.EventRepository;
import com.ense375.simulator.controller.SimulationController;
import com.ense375.simulator.model.Clan;
import com.ense375.simulator.model.LifeEvent;
import com.ense375.simulator.model.PlayerState;
import com.ense375.simulator.model.Territory;
import com.ense375.simulator.view.ConsoleMenuView;

import java.util.List;
import java.util.Scanner;

/**
 * Entry point connecting Model, View, and Controller for the ENSE 375 Life & Territory Simulator.
 */
public class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        ConsoleMenuView view = new ConsoleMenuView(scanner);
        EventRepository repository = new EventRepository();

        view.displayBanner();
        String name = view.promptStewardName();
        Clan clan = view.promptClan();
        Territory territory = view.promptTerritory();

        PlayerState state = new PlayerState(name, clan, territory);
        List<LifeEvent> events = repository.loadEventsFromResource("events.json");
        SimulationController controller = new SimulationController(state, events);

        while (!state.isTerminal()) {
            view.displayStatus(state);
            int action = view.promptAnnualAction();
            boolean effort = view.promptBonusEffort();
            String actionResult = controller.processAnnualAction(action, effort);
            view.displayMessage(actionResult);

            if (state.isTerminal()) {
                break;
            }

            LifeEvent event = controller.getNextEventForCurrentTurn();
            int choiceIdx = view.promptEventChoice(event);
            String eventResult = controller.resolveEventChoice(event, choiceIdx);
            view.displayMessage(eventResult);
        }

        view.displayGameOver(state);
    }
}
