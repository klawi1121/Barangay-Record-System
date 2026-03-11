package utils;

public class PhoneDocument extends javax.swing.text.PlainDocument {
    // Override insertString to filter input - polymorphism
    @Override
    public void insertString(int offs, String str, javax.swing.text.AttributeSet a) 
            throws javax.swing.text.BadLocationException {
        if (str == null) return;
        
        // Filter only digits and plus sign
        StringBuilder filtered = new StringBuilder();
        for (char c : str.toCharArray()) {
            if (Character.isDigit(c) || c == '+') {
                filtered.append(c);
            }
        }
        
        // Validate phone number format (09... or +63...)
        String currentText = getText(0, getLength());
        String newText = currentText.substring(0, offs) + filtered.toString() + currentText.substring(offs);
        String validationText = newText.replaceAll("[^\\d+]", "");
        
        // Allow if empty or matches Philippine phone formats
        if (validationText.isEmpty()) {
            super.insertString(offs, filtered.toString(), a);
        } else if (validationText.startsWith("09") && validationText.length() <= 11) {
            super.insertString(offs, filtered.toString(), a);
        } else if (validationText.startsWith("+63") && validationText.length() <= 13) {
            super.insertString(offs, filtered.toString(), a);
        } else if (validationText.length() <= 1) {
            super.insertString(offs, filtered.toString(), a);
        }
    }
}
