package gui;

import javax.swing.*;

import system.Main;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class CustomChessDialog extends JDialog {

    private String lastClicked = "";
    private char[][] chessBoardState = new char[8][8];

    public CustomChessDialog(Frame parent) {
        super(parent, "Custom Chess Board", true);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
        initComponents();
        pack();
        setLocationRelativeTo(parent);
    }

    private void initComponents() {
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BorderLayout());

        JPanel chessPanel = new JPanel(new GridLayout(8, 8));
        chessPanel.setBorder(BorderFactory.createLineBorder(Color.BLACK));

        // Erstellen des Schachbretts mit Buttons
        for (int row = 0; row < 8; row++) {
            for (int col = 0; col < 8; col++) {
                JButton button = new JButton();
                button.setFont(new Font("Aral", Font.BOLD, 15));
                button.setFocusable(false);
                button.setBackground((row + col) % 2 == 0 ? Color.WHITE : Color.GRAY);
                button.setPreferredSize(new Dimension(60, 60)); // Breite und Höhe der Button
                button.setText("");
                int x = row;
                int y = col;
                button.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        button.setText(lastClicked);
                        chessBoardState[x][y] = lastClicked.isEmpty() ? 0 : lastClicked.charAt(0);
                    }
                });
                chessPanel.add(button);
            }
        }

        contentPanel.add(chessPanel, BorderLayout.CENTER);

        // Hinzufügen eines Panels für die Schachfiguren und Steuerungsknöpfe
        JPanel controlPanel = new JPanel(new BorderLayout());

        // Hinzufügen eines Panels für die Schachfiguren
        JPanel figurePanel = new JPanel(new GridLayout(6, 2)); // 6 Zeilen, 2 Spalten für je 12 Schachfiguren
        figurePanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); // Rand hinzufügen

        // Erstellen der Schaltflächen für die Schachfiguren
        String[] figureNames = {"King", "Queen", "Rook", "Bishop", "Knight", "Pawn"};
        for (String figureName : figureNames) {
            for (String color : new String[]{"White", "Black"}) {
                JButton figureButton = new JButton(color + " " + figureName);
                figureButton.setPreferredSize(new Dimension(120, 30)); // Breite und Höhe der Button
                figureButton.setFocusPainted(false); // Deaktivieren des Fokus-Rahmens
                figureButton.addActionListener(new ActionListener() {
                    @Override
                    public void actionPerformed(ActionEvent e) {
                        if (figureButton.getText().contains("White")) {
                            if (!figureButton.getText().contains("Knight")) {
                                lastClicked = figureButton.getText().substring(6, 7).toUpperCase();
                            } else {
                                lastClicked = "N";
                            }
                        } else {
                            if (!figureButton.getText().contains("Knight")) {
                                lastClicked = figureButton.getText().substring(6, 7).toLowerCase();
                            } else {
                                lastClicked = "n";
                            }
                        }
                    }
                });
                figurePanel.add(figureButton);
            }
        }

        controlPanel.add(figurePanel, BorderLayout.CENTER);

        // Hinzufügen von Löschen- und Fertig-Buttons
        JButton deleteButton = new JButton("Delete");
        deleteButton.setFocusable(false);
        deleteButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                lastClicked = "";
            }
        });
        JButton finishButton = new JButton("Apply");
        finishButton.setFocusable(false);
        finishButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (containsKing('K', chessBoardState) && containsKing('k', chessBoardState)) {
                    Main.customFieldBuild = chessBoardState;
                    dispose();
                } else {
                    JOptionPane.showMessageDialog(CustomChessDialog.this, "Please ensure to place both a white and a black king on the board.");
                }
            }
        });

        JPanel buttonPanel = new JPanel(new GridLayout(1, 2));
        buttonPanel.add(deleteButton);
        buttonPanel.add(finishButton);
        controlPanel.add(buttonPanel, BorderLayout.SOUTH);

        contentPanel.add(controlPanel, BorderLayout.EAST);

        getContentPane().add(contentPanel);
        setSize(600, 400); // Breite des Dialogfensters auf 600 Pixel festlegen
    }
    
    private boolean containsKing(char kingType, char[][] board) {
        for (char[] row : board) {
            for (char piece : row) {
                if (piece == kingType) {
                    return true;
                }
            }
        }
        return false;
    }
}