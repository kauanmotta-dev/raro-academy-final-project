package br.com.raroacademy.rarohardwares.exception.hardware.genericvalidation;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

//Considerar tirar essa classe caso não formos utilizar PATCH
public class StringValidation {
    public static void hasMinSize(String string, Integer minimumValue) {
        if (string.length() < minimumValue) {
            throw new RuntimeException("The minimal value of " + minimumValue + " has not been enforced.");
        }
    }

    public static boolean startsWithLetter(String text) {
        Pattern pattern = Pattern.compile("^\\p{L}");
        Matcher matcher = pattern.matcher(text);
        return matcher.find();
    }
}


