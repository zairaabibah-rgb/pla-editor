package com.pla.editor;

/** Bantuan aksesibilitas Android: semua status dibacakan TalkBack. */
public class Accessibility {
    public static String describeAction(String action, String target) {
        return action + " " + target + " selesai.";
    }
}
