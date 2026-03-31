package com.rimba.system;

import com.rimba.core.GameState;
import com.rimba.model.BurnHandledType;

import javax.swing.JOptionPane;
import java.awt.Component;

public class FirefighterEventSystem {
    public FirefighterResponse promptHelp(Component parent, GameState state) {
        String text = "Pemadam Kebakaran siap membantu setelah kebakaran.\n" +
                "Apakah kamu mau menerima bantuan dengan biaya kecil?";
        int option = JOptionPane.showOptionDialog(
                parent,
                text,
                "Pemadam Kebakaran",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.INFORMATION_MESSAGE,
                null,
                new String[]{"Terima bantuan", "Tangani sendiri"},
                "Terima bantuan");

        if (option == 0) {
            state.addGold(-30);
            state.modifyRisk(-3);
            state.addReputation(2);
            return new FirefighterResponse("Pemadam: Bantuan diterima (gold -30, risk -3, reputation +2).",
                    BurnHandledType.FIREFIGHTER);
        } else if (option == 1) {
            state.modifyRisk(2);
            state.addReputation(-1);
            return new FirefighterResponse("Pemadam: Tangani sendiri (risk +2, reputation -1).",
                    BurnHandledType.NONE);
        }
        return new FirefighterResponse("Pemadam event tidak dijawab.", BurnHandledType.NONE);
    }
}
