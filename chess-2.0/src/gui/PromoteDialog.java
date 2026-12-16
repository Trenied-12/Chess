package gui;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import system.Main;

public class PromoteDialog extends JDialog {

    public PromoteDialog(JFrame parent) {
        
    	super(parent, "Promote to", true);
    	
    	this.setLayout(null);
    	this.setSize((int) (Main.fieldSize * 1.777777778), (int) (Main.fieldSize * 2.0333333333333));
    	this.setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);
    	this.setResizable(false);
        
        JPanel panel = new JPanel();
        panel.setBounds(0, 0, Main.fieldSize * 2, Main.fieldSize * 2);
        panel.setLayout(null);
        
        int size = (int) (Main.fieldSize / 1.25);
        
        Border line = new LineBorder(Color.BLACK);
        Border margin = new EmptyBorder(15, 15, 15, 15);
        Border compound = new CompoundBorder(line, margin);
        
        JButton queenButton = new JButton("Q");
        queenButton.setFocusable(false);
        queenButton.setBounds(0, 0, size, size);
        queenButton.setFont(new Font("Arial", Font.BOLD, 30));
        queenButton.setBackground(new Color(139, 69, 19));
        queenButton.setForeground(Color.white);
        queenButton.setBorder(compound);
        
        JButton rookButton = new JButton("R");
        rookButton.setFocusable(false);
        rookButton.setBounds(size, 0, size, size);
        rookButton.setFont(new Font("Arial", Font.BOLD, 30));
        rookButton.setBackground(new Color(245, 245, 220));
        rookButton.setForeground(Color.black);
        rookButton.setBorder(compound);
        
        JButton bishopButton = new JButton("B");
        bishopButton.setFocusable(false);
        bishopButton.setBounds(0, size, size, size);
        bishopButton.setFont(new Font("Arial", Font.BOLD, 30));
        bishopButton.setBackground(new Color(245, 245, 220));
        bishopButton.setForeground(Color.black);
        bishopButton.setBorder(compound);
        
        JButton knightButton = new JButton("N");
        knightButton.setFocusable(false);
        knightButton.setBounds(size, size, size, size);
        knightButton.setFont(new Font("Arial", Font.BOLD, 30));
        knightButton.setBackground(new Color(139, 69, 19));
        knightButton.setForeground(Color.white);
        knightButton.setBorder(compound);
        
        ActionListener actList = new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				
				if(e.getSource()==queenButton) {
					Main.promoteTo = 'Q';
					dispose();
				}
				
				if(e.getSource()==rookButton) {
					Main.promoteTo = 'R';
					dispose();
				}
				
				if(e.getSource()==bishopButton) {
					Main.promoteTo = 'B';
					dispose();
				}
				
				if(e.getSource()==knightButton) {
					Main.promoteTo = 'N';
					dispose();
				}
				
			}
        	
        };
        
        queenButton.addActionListener(actList);
        rookButton.addActionListener(actList);
        bishopButton.addActionListener(actList);
        knightButton.addActionListener(actList);
        
        panel.add(queenButton);
        panel.add(rookButton);
        panel.add(bishopButton);
        panel.add(knightButton);
        
        this.add(panel);
        this.setLocationRelativeTo(parent);
    }
    
}
