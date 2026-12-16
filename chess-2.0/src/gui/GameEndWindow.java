package gui;

import javax.swing.*;

import system.Main;

import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class GameEndWindow extends JDialog {

    public GameEndWindow(JFrame parent, String winner) {
        super(parent, "Game End", true);
        setSize(300, 200);
        setLocationRelativeTo(parent);
        setResizable(false);
        
        JPanel mainPanel = new JPanel();
        mainPanel.setBackground(Color.DARK_GRAY);
        mainPanel.setLayout(null);
        mainPanel.setBounds(0, 0, this.getWidth(), this.getHeight());
        
        JLabel titleLabel = new JLabel("Game End!");
        titleLabel.setBounds(18, 10, 250, 40);
        titleLabel.setForeground(Color.white);
        titleLabel.setHorizontalAlignment(JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 23));

        JLabel messageLabel = new JLabel(winner + " has won!");
        messageLabel.setBounds(19, 50, 250, 40);
        messageLabel.setForeground(Color.white);
        messageLabel.setHorizontalAlignment(JLabel.CENTER);
        messageLabel.setFont(new Font("Arial", Font.PLAIN, 18));

        JButton closeButton = new JButton("Close");
        closeButton.setBackground(new Color(139, 69, 19));
        closeButton.setForeground(Color.white);
        closeButton.setBorder(BorderFactory.createRaisedBevelBorder());
        closeButton.setBounds(10, 115, 125, 35);
        closeButton.setFocusable(false);
        closeButton.setFont(new Font("Arial", Font.PLAIN, 18));
        closeButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
            	Main.allowFigureMovement = false;
                dispose();
            }
        });
        
        JButton restartButton = new JButton("Restart");
        restartButton.setBackground(new Color(139, 69, 19));
        restartButton.setBorder(BorderFactory.createRaisedBevelBorder());
        restartButton.setForeground(Color.white);
        restartButton.setBounds(148, 115, 125, 35);
        restartButton.setFocusable(false);
        restartButton.setFont(new Font("Arial", Font.PLAIN, 18));
        restartButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Main.restart();
                dispose();
            }
        });

        mainPanel.add(titleLabel);
        mainPanel.add(messageLabel);
        mainPanel.add(closeButton);
        mainPanel.add(restartButton);
        
        add(mainPanel);

        setVisible(true);
    }
}
