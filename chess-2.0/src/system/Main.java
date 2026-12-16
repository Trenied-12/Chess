package system;

import java.awt.Color;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.io.IOException;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSlider;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

import bot.Engine;
import gui.CustomChessDialog;
import gui.GameEndWindow;
import gui.MainFrame;
import gui.PromoteDialog;

public class Main {
	
	static JButton[][] fields;
	public static int fieldSize = 90;
	static MainFrame frame = new MainFrame();
	static String lastClickedFigure = "";
	static int[] lastClickedPosition = {0, 0};
	static ReturnFunctions returnFunction = new ReturnFunctions();
	public static boolean doPromote = false;
	public static char promoteTo = 0;
	static boolean kingMoved = false;
	
	static int engineFieldStart[] = {0, 0};
	static int engineFieldEnd[] = {0, 0};
	
	static Engine engine;
	static int engineStrenght = 10;
	
	static String ImagePath = "C:\\ProgramData\\Chess_2.0_Res\\Chess_2.0_Res\\images\\";

	static ImageIcon whiteKingIcon;
	static ImageIcon blackKingIcon;

	static ImageIcon whiteKnightIcon;
	static ImageIcon blackKnightIcon;

	static ImageIcon whiteRookIcon;
	static ImageIcon blackRookIcon;

	static ImageIcon whiteBishopIcon;
	static ImageIcon blackBishopIcon;

	static ImageIcon whiteQueenIcon;
	static ImageIcon blackQueenIcon;

	static ImageIcon whitePawnIcon;
	static ImageIcon blackPawnIcon;
	
	static boolean wasInvalidMove = false;
	
	static JButton getBestMove;
	
	static JSlider botStrenghtSlider; 
	static JLabel valuePoints;
	
	static JPanel blackProgress;
	
	static boolean isBlackTurn = false; 
	
	static JButton customField;
	
	static int hintCounter = 0;
	
	public static char[][] customFieldBuild = null; 
	
	public static boolean allowedToStart = true;
	
	public static boolean allowFigureMovement = true;
	
	public static void main(String[] args) {
		
		//read safe files
		//
		
		returnFunction.checkForRes();
		
		if(allowedToStart) {
			
			whiteKingIcon = new ImageIcon(ImagePath + "whiteKing.png");
			blackKingIcon = new ImageIcon(ImagePath + "blackKing.png");

			whiteKnightIcon = new ImageIcon(ImagePath + "whiteKnight.png");
			blackKnightIcon = new ImageIcon(ImagePath + "blackKnight.png");

			whiteRookIcon = new ImageIcon(ImagePath + "whiteRook.png");
			blackRookIcon = new ImageIcon(ImagePath + "blackRook.png");
			
			whiteBishopIcon = new ImageIcon(ImagePath + "whiteBishop.png");
			blackBishopIcon = new ImageIcon(ImagePath + "blackBishop.png");

			whiteQueenIcon = new ImageIcon(ImagePath + "whiteQueen.png");
			blackQueenIcon = new ImageIcon(ImagePath + "blackQueen.png");

			whitePawnIcon = new ImageIcon(ImagePath + "whitePawn.png");
			blackPawnIcon = new ImageIcon(ImagePath + "blackPawn.png");
			
			startProgram();
		} else {
			System.exit(0);
		}

	}

	public static void startProgram() {
		
		frame = new MainFrame();
		frame.add(controlPanel());
		frame.add(chessBoard());
		setStartPosition();
		frame.setVisible(true);
		
	}
	
	public static char[][] fieldData() {
		
		char[][] fieldData = new char[8][8];
		
		for(int y = 0; y < 8; y ++) {
			
			for(int x = 0; x < 8; x ++) {
				if(!String.valueOf(fields[x][y].getClientProperty("figureStanding")).isEmpty()) {
					
					fieldData[x][y] = String.valueOf(fields[x][y].getClientProperty("figureStanding")).charAt(0);
				}
				
			}
			
		}
		
		return fieldData;
		
	}
	
	public static void setCorrectFigures() {
		
		for(int y = 0; y < 8; y ++) {
			
			for(int x = 0; x < 8; x ++) {
				
				switch(String.valueOf(fields[x][y].getClientProperty("figureStanding"))) {
					
				case "": 
					fields[x][y].setIcon(null);
					break;
				
				case "p": 
					fields[x][y].setIcon(blackPawnIcon);
					break;
				
				case "r": 
					fields[x][y].setIcon(blackRookIcon);
					break;
					
				case "n": 
					fields[x][y].setIcon(blackKnightIcon);
					break;
					
				case "k": 
					fields[x][y].setIcon(blackKingIcon);
					break;
					
				case "q": 
					fields[x][y].setIcon(blackQueenIcon);
					break;
					
				case "b": 
					fields[x][y].setIcon(blackBishopIcon);
					break;
					
				case "P": 
					fields[x][y].setIcon(whitePawnIcon);
					break;
					
				case "R": 
					fields[x][y].setIcon(whiteRookIcon);
					break;
					
				case "N": 
					fields[x][y].setIcon(whiteKnightIcon);
					break;
					
				case "Q": 
					fields[x][y].setIcon(whiteQueenIcon);
					break;
					
				case "B": 
					fields[x][y].setIcon(whiteBishopIcon);
					break;
					
				case "K": 
					fields[x][y].setIcon(whiteKingIcon);
					break;
					
				default: 
					System.err.println(String.valueOf(fields[x][y].getClientProperty("figureStanding")) + " on Field: " + x +", " + y);
					break;
				}
				
			}
			
		}
		
	}
	
	public static void restart() {
		allowFigureMovement = true;
		hintCounter = 0;
		getBestMove.setText("Show Best Move (" + hintCounter + ")");
    	setDefaultColors();
		setStartPosition();
		
	}
	
	public static JPanel controlPanel() {
		
		JPanel sidePanel = new JPanel();
		sidePanel.setBounds(fieldSize * 8, 0, 264, 800);
		sidePanel.setLayout(null);
		sidePanel.setBackground(Color.DARK_GRAY);
		sidePanel.setBorder(BorderFactory.createRaisedBevelBorder());
		
		JButton resetPosition = new JButton();
		resetPosition.setText("Set Start Position");
		resetPosition.setSize(200, 50);
		resetPosition.setLocation(sidePanel.getWidth() / 2 - resetPosition.getWidth() / 2, 650);
		resetPosition.setFocusable(false);
		resetPosition.setBackground(new Color(139, 69, 19));
		resetPosition.setForeground(Color.white);
		resetPosition.setFont(new Font("Aral", Font.BOLD, 15));
		resetPosition.setBorder(BorderFactory.createRaisedBevelBorder());
		resetPosition.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				restart();
			}
			
		});
		sidePanel.add(resetPosition);
		
		customField = new JButton();
		customField.setText("Create Custom Field");
		customField.setSize(200, 50);
		customField.setLocation(sidePanel.getWidth() / 2 - resetPosition.getWidth() / 2, 590);
		customField.setFocusable(false);
		customField.setBackground(new Color(139, 69, 19));
		customField.setForeground(Color.white);
		customField.setFont(new Font("Aral", Font.BOLD, 15));
		customField.setBorder(BorderFactory.createRaisedBevelBorder());
		customField.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				CustomChessDialog dialog = new CustomChessDialog(frame);
                dialog.setVisible(true);
				
                if(customFieldBuild != null) {
            		allowFigureMovement = true;
                	setCustomBuild();
                }
			}
			
		});
		sidePanel.add(customField);
		
		getBestMove = new JButton();
		getBestMove.setText("Show Best Move (" + hintCounter + ")");
		getBestMove.setSize(200, 50);
		getBestMove.setLocation(sidePanel.getWidth() / 2 - resetPosition.getWidth() / 2, 530);
		getBestMove.setFocusable(false);
		getBestMove.setBackground(new Color(139, 69, 19));
		getBestMove.setForeground(Color.white);
		getBestMove.setFont(new Font("Aral", Font.BOLD, 15));
		getBestMove.setBorder(BorderFactory.createRaisedBevelBorder());
		getBestMove.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				
				if(!isBlackTurn) {
					
					Thread engineThread = new Thread(new Runnable() {
        			    @Override
        			    public void run() {
        			        try {
        						getBestMove.setText("Calculating Best Move...");
        			            isBlackTurn = true;
        			        	hintCounter ++;
        			        	
        			        	setDefaultColors();
        			            Engine engine = new Engine();
        			            String bestMove = engine.getBestMove(returnFunction.getFEN(fieldData(), " w "), 25);
        			            
        			            try {
        			            
        			            	paintBestMove(bestMove);
        			            
        			            } catch (NumberFormatException e) {
        			            	System.err.println("NumberFormatException.forInputString at engine \"processBestMove(bestMove);}\"");
        			            }

        						getBestMove.setText("Show Best Move (" + hintCounter + ")");
        			            isBlackTurn = false;
        			            
        			        } catch (IOException e1) {
        			            e1.printStackTrace();
        			        }
        			    }
        			});
        			engineThread.start();
					
				}
				
			}
			
		});
		sidePanel.add(getBestMove);
		
		JLabel Title = new JLabel("<html>Chess 2.0<br/> Developer: Trenied <br/><br/><br/>Engine Strenght: </html>");
		Title.setFont(new Font("Aral", Font.BOLD, 20));
		Title.setFocusable(false);
		Title.setForeground(Color.white);
		Title.setBackground(new Color(139, 69, 19));
		Title.setSize(200, 200);
		Title.setLocation(sidePanel.getWidth() / 2 - Title.getWidth() / 2, -10);
		
		sidePanel.add(Title);
		
		botStrenghtSlider = new JSlider(JSlider.HORIZONTAL, 0, 25, engineStrenght);  
		botStrenghtSlider.setSize(200, 50);
		botStrenghtSlider.setLocation(sidePanel.getWidth() / 2 - botStrenghtSlider.getWidth() / 2, 160);
		botStrenghtSlider.setBackground(Color.DARK_GRAY);
		botStrenghtSlider.setForeground(Color.white);
		botStrenghtSlider.setMinorTickSpacing(1);
		botStrenghtSlider.setMajorTickSpacing(5);
		botStrenghtSlider.setPaintTicks(true);
		botStrenghtSlider.setPaintLabels(true);
		botStrenghtSlider.setToolTipText("Engine Strenght: " + String.valueOf(botStrenghtSlider.getValue()));
		botStrenghtSlider.addChangeListener((ChangeListener) new ChangeListener() {

			@Override
			public void stateChanged(ChangeEvent e) {
				
				engineStrenght = botStrenghtSlider.getValue();
				botStrenghtSlider.setToolTipText("Engine Strenght: " + String.valueOf(botStrenghtSlider.getValue()));
				
				if(engineStrenght == 0) {
					engineStrenght = 1;
				}
				
			}
			
		});
		sidePanel.add(botStrenghtSlider);
		
		valuePoints = new JLabel("");
		valuePoints.setFont(new Font("Aral", Font.BOLD, 20));
		valuePoints.setFocusable(false);
		valuePoints.setForeground(Color.white);
		valuePoints.setBackground(new Color(139, 69, 19));
		valuePoints.setSize(200, 50);
		valuePoints.setLocation(sidePanel.getWidth() / 2 - Title.getWidth() / 2, 335);
		sidePanel.add(valuePoints);
		
		JPanel leadingBackground = new JPanel(); 
		leadingBackground.setBorder(BorderFactory.createLineBorder(Color.white));
		leadingBackground.setLayout(null);
		leadingBackground.setBounds(3, 3, 10, 714);
		
		blackProgress = new JPanel();
		blackProgress.setBackground(Color.black);
		blackProgress.setBounds(0, 0, 10, 714 / 2);
		leadingBackground.add(blackProgress);
		
		sidePanel.add(leadingBackground);
		
		return sidePanel;
	}
	
	public static void updateProgressBar() {
		
		int[] points = returnFunction.getPoints(fieldData());
		int whitePoints = points[0];
		int blackPoints = points[1];
		double percentage;
		
		if (whitePoints == blackPoints) {
			valuePoints.setText("0");
		    percentage = 0.5; // Gleichstand, der schwarze Balken nimmt 50% der maximalen Höhe ein
		} else if (whitePoints > blackPoints) {
			valuePoints.setText("+" + (whitePoints - blackPoints));
		    percentage = 0.5 - ((whitePoints - blackPoints) / (2.0 * whitePoints)); // Weiß führt, schwarzer Balken wird kleiner
		} else {
			valuePoints.setText("-" + (blackPoints - whitePoints));
		    percentage = 0.5 + ((blackPoints - whitePoints) / (2.0 * blackPoints)); // Schwarz führt, schwarzer Balken wird größer
		}

		int maxHeight = 714; // Maximale Höhe des schwarzen Panels
		int blackHeight = (int) (maxHeight * percentage); // Höhe des schwarzen Panels basierend auf dem Prozentsatz

		blackProgress.setBounds(0, 0, 10, blackHeight);
		
	}
	
	public static void setCustomBuild() {
		kingMoved = false;
	    customField.setEnabled(true);
	    botStrenghtSlider.setEnabled(true);
	    lastClickedFigure = "";

	    // Clear the chessboard
	    for (int y = 0; y < 8; y++) {
	        for (int x = 0; x < 8; x++) {
	            fields[x][y].putClientProperty("figureStanding", "");
	        }
	    }

	    // Apply the custom build to the chessboard
	    for (int y = 0; y < 8; y++) {
	        for (int x = 0; x < 8; x++) {
	            if (customFieldBuild[x][y] != 0) {
	                fields[y][x].putClientProperty("figureStanding", customFieldBuild[x][y]);
	            }
	        }
	    }

	    setCorrectFigures();
	    updateProgressBar();
	    customFieldBuild = null;
	}
	
	public static void setStartPosition() {
		
		kingMoved = false;
		customField.setEnabled(true);
		botStrenghtSlider.setEnabled(true);
		
		lastClickedFigure = "";
		
	    fields[0][0].putClientProperty("figureStanding", "r");
	    fields[1][0].putClientProperty("figureStanding", "n");
	    fields[2][0].putClientProperty("figureStanding", "b");
	    fields[3][0].putClientProperty("figureStanding", "q");
	    fields[4][0].putClientProperty("figureStanding", "k");
	    fields[5][0].putClientProperty("figureStanding", "b");
	    fields[6][0].putClientProperty("figureStanding", "n");
	    fields[7][0].putClientProperty("figureStanding", "r");
	    
	    for (int x = 0; x < 8; x++) {
	        fields[x][1].putClientProperty("figureStanding", "p");
	    }
	    
	    for (int y = 2; y < 6; y++) {
	        for (int x = 0; x < 8; x++) {
		        fields[x][y].putClientProperty("figureStanding", "");
	        }
	    }
		
	    for (int x = 0; x < 8; x++) {
	        fields[x][6].putClientProperty("figureStanding", "P");
	    }
	    
	    fields[0][7].putClientProperty("figureStanding", "R");
	    fields[1][7].putClientProperty("figureStanding", "N");
	    fields[2][7].putClientProperty("figureStanding", "B");
	    fields[3][7].putClientProperty("figureStanding", "Q");
	    fields[4][7].putClientProperty("figureStanding", "K");
	    fields[5][7].putClientProperty("figureStanding", "B");
	    fields[6][7].putClientProperty("figureStanding", "N");
	    fields[7][7].putClientProperty("figureStanding", "R");
		
	    setCorrectFigures();
		updateProgressBar();
	}

	public static JPanel chessBoard() {
		JPanel board = new JPanel();
		board.setBounds(0, 0, 800, 800);
		board.setLayout(null);
		
		fields = new JButton[8][8];
		
		for(int y = 0; y < 8; y ++) {
		    for(int x = 0; x < 8; x ++) {
		        fields[x][y] = new JButton();
		        fields[x][y].setBounds(x * fieldSize, y * fieldSize, fieldSize, fieldSize);
		        fields[x][y].addActionListener(fieldClickAction);
		        fields[x][y].setFocusable(false);
		        fields[x][y].setFont(new Font("Arial", Font.BOLD, 40));
		        fields[x][y].putClientProperty("fieldX", x+"");
		        fields[x][y].putClientProperty("fieldY", y+"");
		        fields[x][y].setBorder(BorderFactory.createLoweredBevelBorder());

		        if((x + y) % 2 == 0) {
		            fields[x][y].setBackground(new Color(139, 69, 19));
		            fields[x][y].setForeground(Color.white);
		        } else {
		            fields[x][y].setBackground(new Color(245, 245, 220));
		            fields[x][y].setForeground(Color.black);
		        }

		        board.add(fields[x][y]);
		    }
		}
		
		return board;
	}
	
	public static void setDefaultColors() {
		
		for(int y = 0; y < 8; y ++) {
		    for(int x = 0; x < 8; x ++) {
		        if((x + y) % 2 == 0) {
		            fields[x][y].setBackground(new Color(139, 69, 19));
		            fields[x][y].setForeground(Color.white);
		        } else {
		            fields[x][y].setBackground(new Color(245, 245, 220));
		            fields[x][y].setForeground(Color.black);
		        }
		    }
		}
		
	}
	
	public static char getFigureOnField(int x, int y, char[][] fieldData) {
		char figure = 0;
		
		
		
		return figure;
	}
	
	public static ActionListener fieldClickAction = new ActionListener() {
	    @Override
	    public void actionPerformed(ActionEvent e) {
	    	
	    	if(allowFigureMovement) {
	    	
		    	setDefaultColors();
		        JButton clickedButton = (JButton) e.getSource();
		        int currentClickedX = Integer.valueOf((String) clickedButton.getClientProperty("fieldX"));
		        int currentClickedY = Integer.valueOf((String) clickedButton.getClientProperty("fieldY"));
		        
		        if(String.valueOf(fields[currentClickedX][currentClickedY].getClientProperty("figureStanding")).equals("") || 
		        		returnFunction.isLowerCase(String.valueOf(fields[currentClickedX][currentClickedY].getClientProperty("figureStanding")))) {
	        		
	        		if(lastClickedFigure.equals("")) {
		        		
		        	} else {
		        		
		        		if(returnFunction.isValidMove(lastClickedPosition[0], lastClickedPosition[1], currentClickedX, currentClickedY, fieldData()) && !isBlackTurn) {
		        			
		        	    	setDefaultColors();
		        			
		        			if(doPromote) {
		        				PromoteDialog dialog = new PromoteDialog(frame);
		        	            dialog.setVisible(true);
		        	            
		        	            fields[lastClickedPosition[0]][lastClickedPosition[1]].putClientProperty("figureStanding", "");
		        	            fields[currentClickedX][currentClickedY].putClientProperty("figureStanding", String.valueOf(promoteTo));
		        	            
		        	            promoteTo = 0;
		        				doPromote = false;
	
		        				botStrenghtSlider.setEnabled(false);
		        				customField.setEnabled(false);
		        			} else {
			        		
		        				fields[lastClickedPosition[0]][lastClickedPosition[1]].putClientProperty("figureStanding", "");
		        	            fields[currentClickedX][currentClickedY].putClientProperty("figureStanding", lastClickedFigure);
	
		        	    		botStrenghtSlider.setEnabled(false);
		        				customField.setEnabled(false);
		        			}
		        			
		        			isBlackTurn = true; 
		        			
		        			if(getFigureOnField(lastClickedPosition[0], lastClickedPosition[1], fieldData()) == 'K') {
		        				kingMoved = true;
		        			}
		        			
		        			setCorrectFigures();
		        			updateProgressBar();
		        			
		        			Thread engineThread = new Thread(new Runnable() {
		        			    @Override
		        			    public void run() {
		        			        try {
		        			            Engine engine = new Engine();
		        			            String bestMove = engine.getBestMove(returnFunction.getFEN(fieldData(), " b "), engineStrenght);
		        			            
		        			            try {
		        			            
		        			            processBestMove(bestMove);
		        			            
		        			            } catch (NumberFormatException e) {
		        			            	
		        			            }
		        			            
		        			            isBlackTurn = false;
		        			            setCorrectFigures();
		        			    		updateProgressBar();
		        			            
		        			    		// TODO Game End -> 
		        			    		
		        			    		String bCopy = engine.getBestMove(returnFunction.getFEN(fieldData(), " w "), 1);;
		        			    	    String[] moves = bCopy.split("\\s+");
		        			    	    
		        			    	    if (moves.length < 2) {
		        			    	        System.err.println("Ungültiges Format für bestMove-String");
		        			    	        return;
		        			    	    }
		        			    	    
		        			    	    String bestMoveStr = moves[1];
		        			    	    String fromSquare = bestMoveStr.substring(0, 2);
		        			    	    
		        			    	    if(fromSquare.equals("(n")) {
		        			    	    	System.out.println("Black won");
		        			    	    	GameEndWindow gameEnd = new GameEndWindow(frame, "Black");
		        			    	    }
		        			    	    
		        			    	    // <- Game End TODO
		        			            
		        			        } catch (IOException e1) {
		        			            e1.printStackTrace();
		        			        }
		        			    }
		        			});
		        			engineThread.start();
		        			
		        		} else {
		        	    	setDefaultColors();
		        	    	
		        	    	fields[lastClickedPosition[0]][lastClickedPosition[1]].setBackground(Color.red);
		        	    	fields[currentClickedX][currentClickedY].setBackground(Color.red);
		        	    	wasInvalidMove = true;
		        		}
		        		
		        	}
	        		
		        	lastClickedFigure = "";
		        	
		        	if(!wasInvalidMove) {
		        	
			        	if((lastClickedPosition[0] + lastClickedPosition[1]) % 2 == 0) {
				            fields[lastClickedPosition[0]][lastClickedPosition[1]].setBackground(new Color(139, 69, 19));
				            fields[lastClickedPosition[0]][lastClickedPosition[1]].setForeground(Color.white);
				        } else {
				            fields[lastClickedPosition[0]][lastClickedPosition[1]].setBackground(new Color(245, 245, 220));
				            fields[lastClickedPosition[0]][lastClickedPosition[1]].setForeground(Color.black);
				        }
		        	
		        	} 
		        	wasInvalidMove = false;
		        	
		        } else {
		        	
		        	lastClickedFigure = String.valueOf(fields[currentClickedX][currentClickedY].getClientProperty("figureStanding"));
		        	fields[currentClickedX][currentClickedY].setBackground(new Color(255, 255, 0));
		        	fields[currentClickedX][currentClickedY].setForeground(Color.black);
		        	
		        	if(lastClickedFigure.equals("") || returnFunction.isLowerCase(lastClickedFigure)) {
		        		
		        		
		        		
		        	} else {
		
		        		if(!returnFunction.isLowerCase(String.valueOf(fields[currentClickedX][currentClickedY].getClientProperty("figureStanding")))) {
		        			
			        		
			        		
			        		//ERROR BEI ENTFÄRBEN WENN SELBE FIGUR MEHRFACH VERSETZT WIRD TODO
			        		
			        		if((lastClickedPosition[0] + lastClickedPosition[1]) % 2 == 0) {
					            fields[lastClickedPosition[0]][lastClickedPosition[1]].setBackground(new Color(139, 69, 19));
					            fields[lastClickedPosition[0]][lastClickedPosition[1]].setForeground(Color.white);
					        } else {
					            fields[lastClickedPosition[0]][lastClickedPosition[1]].setBackground(new Color(245, 245, 220));
					            fields[lastClickedPosition[0]][lastClickedPosition[1]].setForeground(Color.black);
					        }
			        		
		        		}
		        	}
		        	
		        }
		        
		        lastClickedPosition[0] = currentClickedX;
		        lastClickedPosition[1] = currentClickedY;
		        
		        System.out.println();
		        
		    }
    		
    	}
	    
	};
	
	public static void processBestMove(String bestMove) {
	    String[] moves = bestMove.split("\\s+");
	    
	    if (moves.length < 2) {
	        System.err.println("Ungültiges Format für bestMove-String (Input: " + bestMove + " )");
	        return;
	    }
	    
	    String bestMoveStr = moves[1];
	    String fromSquare = bestMoveStr.substring(0, 2);
	    String toSquare = bestMoveStr.substring(2, 4);
	    
	    if(fromSquare.equals("(n")) {
	    	System.out.println("White won -> But Check If its Draw");
	    	GameEndWindow gameEnd = new GameEndWindow(frame, "White");
	    	return;
	    }
	    
	    System.out.println("Bester Zug: " + fromSquare + " -> " + toSquare);
	    
	    int startFieldX = 0; 
	    int startFieldY = 7 - (Integer.valueOf(fromSquare.substring(1, 2)) - 1); 
	    int targetFieldX = 0; 
	    int targetFieldY = 7 - (Integer.valueOf(toSquare.substring(1, 2)) - 1); 
	    
	    switch(fromSquare.substring(0, 1)) {
	    
	    case "a": 
	    	startFieldX = 0;
	    	break;
	    	
	    case "b": 
	    	startFieldX = 1;
	    	break;
	    	
	    case "c": 
	    	startFieldX = 2;
	    	break;
	    	
	    case "d": 
	    	startFieldX = 3;
	    	break;
	    	
	    case "e": 
	    	startFieldX = 4;
	    	break;
	    	
	    case "f": 
	    	startFieldX = 5;
	    	break;
	    	
	    case "g": 
	    	startFieldX = 6;
	    	break;
	    	
	    case "h": 
	    	startFieldX = 7;
	    	break;
	    
	    }
	    
	    switch(toSquare.substring(0, 1)) {
	    
	    case "a": 
	    	targetFieldX = 0;
	    	break;
	    	
	    case "b": 
	    	targetFieldX = 1;
	    	break;
	    	
	    case "c": 
	    	targetFieldX = 2;
	    	break;
	    	
	    case "d": 
	    	targetFieldX = 3;
	    	break;
	    	
	    case "e": 
	    	targetFieldX = 4;
	    	break;
	    	
	    case "f": 
	    	targetFieldX = 5;
	    	break;
	    	
	    case "g": 
	    	targetFieldX = 6;
	    	break;
	    	
	    case "h": 
	    	targetFieldX = 7;
	    	break;
	    
	    }
	    
	    engineFieldStart[0] = startFieldX; 
	    engineFieldStart[1] = startFieldY; 
	    engineFieldEnd[0] = targetFieldX; 
	    engineFieldEnd[1] = targetFieldY; 
	    
    	fields[startFieldX][startFieldY].setBackground(new Color(255, 255, 0));
    	fields[startFieldX][startFieldY].setForeground(Color.black);

    	fields[targetFieldX][targetFieldY].setBackground(new Color(255, 255, 0));
    	fields[targetFieldX][targetFieldY].setForeground(Color.black);
    	
	    String movedFigure = String.valueOf(fields[startFieldX][startFieldY].getClientProperty("figureStanding"));
	    
	    fields[startFieldX][startFieldY].putClientProperty("figureStanding", "");
	    fields[targetFieldX][targetFieldY].putClientProperty("figureStanding", movedFigure);
	    
	}
	
	public static void paintBestMove(String bestMove) {
	    String[] moves = bestMove.split("\\s+");
	    
	    if (moves.length < 2) {
	        System.err.println("Ungültiges Format für bestMove-String");
	        return;
	    }
	    
	    String bestMoveStr = moves[1];
	    String fromSquare = bestMoveStr.substring(0, 2);
	    String toSquare = bestMoveStr.substring(2, 4);
	    
	    if(fromSquare.equals("(n")) {
	    	System.out.println("Black won");
	    	return;
	    }
	    
	    System.out.println("Bester Zug: " + fromSquare + " -> " + toSquare);
	    
	    int startFieldX = 0; 
	    int startFieldY = 7 - (Integer.valueOf(fromSquare.substring(1, 2)) - 1); 
	    int targetFieldX = 0; 
	    int targetFieldY = 7 - (Integer.valueOf(toSquare.substring(1, 2)) - 1); 
	    
	    switch(fromSquare.substring(0, 1)) {
	    
	    case "a": 
	    	startFieldX = 0;
	    	break;
	    	
	    case "b": 
	    	startFieldX = 1;
	    	break;
	    	
	    case "c": 
	    	startFieldX = 2;
	    	break;
	    	
	    case "d": 
	    	startFieldX = 3;
	    	break;
	    	
	    case "e": 
	    	startFieldX = 4;
	    	break;
	    	
	    case "f": 
	    	startFieldX = 5;
	    	break;
	    	
	    case "g": 
	    	startFieldX = 6;
	    	break;
	    	
	    case "h": 
	    	startFieldX = 7;
	    	break;
	    
	    }
	    
	    switch(toSquare.substring(0, 1)) {
	    
	    case "a": 
	    	targetFieldX = 0;
	    	break;
	    	
	    case "b": 
	    	targetFieldX = 1;
	    	break;
	    	
	    case "c": 
	    	targetFieldX = 2;
	    	break;
	    	
	    case "d": 
	    	targetFieldX = 3;
	    	break;
	    	
	    case "e": 
	    	targetFieldX = 4;
	    	break;
	    	
	    case "f": 
	    	targetFieldX = 5;
	    	break;
	    	
	    case "g": 
	    	targetFieldX = 6;
	    	break;
	    	
	    case "h": 
	    	targetFieldX = 7;
	    	break;
	    
	    }
	    
	    engineFieldStart[0] = startFieldX; 
	    engineFieldStart[1] = startFieldY; 
	    engineFieldEnd[0] = targetFieldX; 
	    engineFieldEnd[1] = targetFieldY; 
	    
    	fields[startFieldX][startFieldY].setBackground(Color.orange);
    	fields[startFieldX][startFieldY].setForeground(Color.black);

    	fields[targetFieldX][targetFieldY].setBackground(Color.orange);
    	fields[targetFieldX][targetFieldY].setForeground(Color.black);
	    
	}
	
}
