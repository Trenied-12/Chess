package chess;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.awt.AWTException;
import java.awt.Color;
import java.awt.Font;
import java.awt.MouseInfo;
import java.awt.Point;
import java.awt.PointerInfo;
import java.awt.Robot;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.awt.event.KeyListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;

import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.LineUnavailableException;
import javax.sound.sampled.UnsupportedAudioFileException;
import javax.swing.border.Border;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.*;

public class CreateField {
	
	public static String thisVersion = "1.9";
	
	static boolean switchBool = true;
	
	static boolean MenuVisible = false;
	static JPanel MenuPanel, EndGamePanel;
	
	static JLabel WhiteFarmer1, WhiteFarmer2, WhiteFarmer3, WhiteFarmer4, WhiteFarmer5, WhiteFarmer6, WhiteFarmer7, WhiteFarmer8, 
	BlackFarmer1, BlackFarmer2, BlackFarmer3, BlackFarmer4, BlackFarmer5, BlackFarmer6, BlackFarmer7, BlackFarmer8, 
	BlackHorse1, BlackHorse2, BlackKing, BlackQueen, BlackRunner1, BlackRunner2, BlackTower1, BlackTower2,
	WhiteHorse1, WhiteHorse2, WhiteKing, WhiteQueen, WhiteRunner1, WhiteRunner2, WhiteTower1, WhiteTower2;
	
	static DefaultTableModel tableModel;
	
	static JLabel TitleLabel;
	
	static JTable PullList;
	static JScrollPane ScrollPane;
	
	static ImageIcon WhiteFarmerModel, WhiteHorseModel, WhiteKingModel, WhiteQueenModel, WhiteRunnerModel, WhiteTowerModel, BlackFarmerModel, BlackHorseModel, BlackKingModel, BlackQueenModel, BlackRunnerModel, BlackTowerModel;
	
	static boolean inEndGameMenu = false;
	
	static int LastSavedField[] = new int[2];
	
	static boolean DeactivateInput = false;
	
	static int ChessBotStrenght = 2;
	
    static JButton MenuFirst, MenuLast, MenuNext, MenuLatest;
    
	private static JTextField timerTextField;
	private static Timer timer;
	private static long startTime;
	
	public static boolean FirstMove = true;
	public static boolean GameStopped = false;
	
	public static boolean DotsActive = false;
	public static JLabel LastClicked = null;
	
	public static JPanel[][] chessField = new JPanel[9][9];
	
	static boolean DraggingFigure = false;
	
	static JLayeredPane LayeredPane = new JLayeredPane();
	
	public static boolean GameEnd = false;
	
	static String OldFieldBuild;
	
	public static boolean isButtonPressed = false;
	
	public static boolean AllowNextMove = true;
	
	public static String totalPlayerRating = "0";
	public static String totalPeakRating = "0";
	public static String singlePeakRating = "0";
	public static String bestBeatenBotRating = "0";
	public static String gamesPlayed = "0";
	public static String gamesWon = "0";
	public static String drawGamesCount = "0";
	public static String fastestGameDuration = "0";
	public static String longestGameDuration = "0";
	public static String averageMovesPerGame = "0";
	
	public static String Winner = "/";

	static FileManager FM = new FileManager();
	
	private static void AddContent(JFrame frame) {
		
		boolean white = true;
		
		for(int y = 0; y < 9; y ++) {
			
			for(int x = 0; x < 9; x ++) {
				
				chessField[x][y] = new JPanel();
				chessField[x][y].setBounds(x*75, y*75, 75, 75);
				chessField[x][y].setBorder(BorderFactory.createLoweredBevelBorder());
				if(white) {
					chessField[x][y].setBackground(new Color(140,100,50));
				} else {
					chessField[x][y].setBackground(Color.DARK_GRAY);
				}
				
				LayeredPane.add(chessField[x][y], Integer.valueOf(0));

				white = !white;
			}
			
		}
		
	}
	
	public static void main(String[] args) {
		boolean hasConnection = FM.hasConnection();
		
		if(hasConnection) {
			FM.DownloadFiles();
		}
		
		FM.setLocalUserData();
		
		totalPlayerRating = FM.getTotalPlayerRating();
        totalPeakRating = FM.getTotalPeakRating();
        singlePeakRating = FM.getSinglePeakRating();
        bestBeatenBotRating = FM.getBestBeatenBotRating();
        gamesPlayed = FM.getGamesPlayed();
        gamesWon = FM.getGamesWon();
        drawGamesCount = FM.getDrawGamesCount();
        fastestGameDuration = FM.getFastestGameDuration();
        longestGameDuration = FM.getLongestGameDuration();
        averageMovesPerGame = FM.getAverageMovesPerGame();
        
        boolean showUpdateMessage = false;
		if(!FM.getPreviousProgramPath().equals("")) {
			deleteOldJar();
			FM.saveData();
			showUpdateMessage = true;
		}
        
		JFrame frame = new JFrame(); 
		frame.setTitle("Chess (Version: " + thisVersion + ")");
		frame.setSize(900, 639);
		frame.setResizable(false);
		frame.setLocationRelativeTo(null);
		frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
		frame.addKeyListener(new KeyListener() {

			@Override
			public void keyTyped(KeyEvent e) {
				
			}

			@Override
			public void keyPressed(KeyEvent e) {
				
			}

			@Override
			public void keyReleased(KeyEvent e) {
				
				if(e.getKeyCode()==27&&!inEndGameMenu) {
					if(!MenuVisible) {
						showMenu();
					} else {
						killMenu();
					}
					MenuVisible = !MenuVisible;
				}
				
			}
			
			
			
		});
		
		CreateMenu(frame);
		CreateEndGameMenu(frame);
		createSideMenu(frame);
		CreateLayeredPane(frame);
		
		AddFigures(frame);
		AddFieldNames(frame);
		AddContent(frame);

		frame.setIconImage(BlackHorseModel.getImage());
		
		frame.add(LayeredPane);
		frame.setVisible(true);

		String LatestChessVersion = FM.getLatestVersion();
		if(showUpdateMessage) {
			FM.UpdateCompleted(frame, thisVersion, LatestChessVersion, BlackHorseModel);
		}
		
		if(hasConnection) {
			if(Integer.valueOf(thisVersion.replace(".", ""))<Integer.valueOf(LatestChessVersion.replace(".", ""))) {
				FM.RequestUpdate(frame, thisVersion, LatestChessVersion, BlackHorseModel);
				if(FM.Update) {
					FM.saveDataBeforeUpdate();
					FM.Update();
					System.exit(0);
				}
			}
		}
	}

	public static void deleteOldJar() {
		
		String jarPath = FM.getPreviousProgramPath();
		
		try {
			
			System.out.println("Deleting");
			
			if(!jarPath.contains("eclipse-workspace") && jarPath.substring(jarPath.length() - 4).equals(".jar")) {
			
		        try {
		            Path jarFilePath = Paths.get(jarPath);
		            
		            if (Files.exists(jarFilePath) && Files.isRegularFile(jarFilePath)) {
		                Files.delete(jarFilePath);
		            }
		        } catch (IOException e) {
		            e.printStackTrace();
		        }
		        
			}
		
		} catch (StringIndexOutOfBoundsException e) {
			System.err.println("Tried to delete File!");
		}
		
	}
	
	private static void CreateLayeredPane(JFrame frame) {
		LayeredPane.setBounds(0, 0, 600, 600);
	}

	public static DefaultTableModel overwriteLine(int Row, int Cell, String newValue) {
		
		Row--;

		String RowNumberValue = tableModel.getValueAt(Row, 0).toString();
		String WhiteValue = tableModel.getValueAt(Row, 1).toString();
		String BlackValue = tableModel.getValueAt(Row, 2).toString();

		switch (Cell) {
		    case 1:
		        WhiteValue = newValue;
		        break;

		    case 2:
		        BlackValue = newValue;
		        break;
		}

		tableModel.setValueAt(RowNumberValue, Row, 0);
		tableModel.setValueAt(WhiteValue, Row, 1);
		tableModel.setValueAt(BlackValue, Row, 2);

		return tableModel;
	}
	
	public static void addLine() {
		
		tableModel.insertRow(tableModel.getRowCount(), new Object[] { (tableModel.getRowCount()+1)+".", "", "" });
		
	}
	
	@SuppressWarnings("serial")
	public static void createSideMenu(JFrame frame) {
		
		JPanel Bg = new JPanel();
		Bg.setBounds(601, 0, 283, 600);
		Bg.setBackground(new Color(140,100,60));
		Bg.setBorder(BorderFactory.createRaisedBevelBorder());
		Bg.setLayout(null);
		
		tableModel = new DefaultTableModel() {

		    @Override
		    public boolean isCellEditable(int row, int column) {
		       return false;
		    }
		};
		
		PullList = new JTable(tableModel);
		
		tableModel.addColumn("Move");
		tableModel.addColumn("White");
		tableModel.addColumn("Black");
		
		PullList.setCellSelectionEnabled(true);
		PullList.setBackground(Color.DARK_GRAY);
		PullList.setForeground(Color.white);
		PullList.setFont(new Font("", Font.BOLD, 15));
		PullList.getColumnModel().setColumnMargin(5);
		PullList.getTableHeader().setReorderingAllowed(false);
		PullList.setRowHeight(25);
		PullList.addMouseListener(new MouseListener() {

			@Override
			public void mouseClicked(MouseEvent e) {
				
			}

			@Override
			public void mousePressed(MouseEvent e) {
                int selectedRow = PullList.rowAtPoint(e.getPoint());
                int selectedColumn = PullList.columnAtPoint(e.getPoint());
                
                if(selectedColumn == 0 && !CellIsEmpty(selectedRow, 1)) {
					PullList.changeSelection(selectedRow, 1, false, false);
                }
			}

			@Override
			public void mouseReleased(MouseEvent e) {
                int selectedRow = PullList.rowAtPoint(e.getPoint());
                int selectedColumn = PullList.columnAtPoint(e.getPoint());
                
                if(selectedColumn == 0 && !CellIsEmpty(selectedRow, 1)) {
					PullList.changeSelection(selectedRow, 1, false, false);
                }
			}

			@Override
			public void mouseEntered(MouseEvent e) {
				
			}

			@Override
			public void mouseExited(MouseEvent e) {
				
			}
			
		});
		PullList.addMouseMotionListener(new MouseMotionListener() {

			@Override
			public void mouseDragged(MouseEvent e) {
				
                int selectedRow = PullList.rowAtPoint(e.getPoint());
                int selectedColumn = PullList.columnAtPoint(e.getPoint());
                
                if(selectedColumn == 0) {
                	selectedColumn++;
                }
                
				PullList.changeSelection(selectedRow, selectedColumn, false, false);
				
			}

			@Override
			public void mouseMoved(MouseEvent e) {
				
			}
			
		});
		PullList.addKeyListener(new KeyListener() {

			@Override
			public void keyTyped(KeyEvent e) {
				
			}

			@Override
			public void keyPressed(KeyEvent e) {
				
			}

			@Override
			public void keyReleased(KeyEvent e) {
				
				if(e.getKeyCode()==27&&!inEndGameMenu) {
					if(!MenuVisible) {
						showMenu();
					} else {
						killMenu();
					}
					MenuVisible = !MenuVisible;
				}
				
			}
			
		});
		PullList.addComponentListener(new ComponentAdapter() {
		    public void componentResized(ComponentEvent e) {
		    	PullList.scrollRectToVisible(PullList.getCellRect(PullList.getRowCount()-1, 0, true));
		    }
		});
		
        ScrollPane = new JScrollPane(PullList);
        ScrollPane.setBounds(10, 75, 262, 450);
        ScrollPane.setOpaque(false);
        ScrollPane.getViewport().setOpaque(false);
        ScrollPane.setBorder(BorderFactory.createEmptyBorder());
        
        MenuFirst = new JButton();
        MenuFirst.setText("<<"); 
        MenuFirst.setToolTipText("First Move");
        MenuFirst.setBounds(10, 545, 61, 40);
        MenuFirst.setFocusable(false);
        MenuFirst.setFont(new Font("",Font.PLAIN, 18));
        MenuFirst.setBackground(Color.DARK_GRAY);
        MenuFirst.setForeground(Color.white);
        MenuFirst.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				
				if(!CellIsEmpty(0, 1)) {
					PullList.changeSelection(0, 1, false, false);
				}
				
			}
			
		});
        
        MenuLast = new JButton();
        MenuLast.setText("<"); 
        MenuLast.setToolTipText("Previous Move");
        MenuLast.setBounds(MenuFirst.getX()+MenuFirst.getWidth()+5, 545, MenuFirst.getWidth(), 40);
        MenuLast.setFocusable(false);
        MenuLast.setFont(new Font("",Font.PLAIN, 18));
        MenuLast.setBackground(Color.DARK_GRAY);
        MenuLast.setForeground(Color.white);
        MenuLast.addMouseListener(new MouseListener() {

			@Override
			public void mouseClicked(MouseEvent e) {
				
			}

			@Override
			public void mousePressed(MouseEvent e) {
				
				if(SwingUtilities.isLeftMouseButton(e)) {
					isButtonPressed = true;
	                new Thread(new HoldActionLast()).start();
        		}
				
			}

			@Override
			public void mouseReleased(MouseEvent e) {
				if(SwingUtilities.isLeftMouseButton(e)) {
					isButtonPressed = false;
				}
			}

			@Override
			public void mouseEntered(MouseEvent e) {
				
			}

			@Override
			public void mouseExited(MouseEvent e) {
				if(isButtonPressed) {
					try {
						Robot r = new Robot();
						r.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
					} catch (AWTException e1) {
						e1.printStackTrace();
					}
				}
			}
        	
        });
        
        MenuNext = new JButton();
        MenuNext.setText(">"); 
        MenuNext.setToolTipText("Next Move");
        MenuNext.setBounds(MenuLast.getX()+MenuLast.getWidth()+5, 545, MenuLast.getWidth(), 40);
        MenuNext.setFocusable(false);
        MenuNext.setFont(new Font("",Font.PLAIN, 18));
        MenuNext.setBackground(Color.DARK_GRAY);
        MenuNext.setForeground(Color.white);
        MenuNext.addMouseListener(new MouseListener() {

			@Override
			public void mouseClicked(MouseEvent e) {
				
			}

			@Override
			public void mousePressed(MouseEvent e) {

				if(SwingUtilities.isLeftMouseButton(e)) {
					isButtonPressed = true;
	                new Thread(new HoldActionNext()).start();
				}
				
			}

			@Override
			public void mouseReleased(MouseEvent e) {
				if(SwingUtilities.isLeftMouseButton(e)) {
					isButtonPressed = false;
				}
			}

			@Override
			public void mouseEntered(MouseEvent e) {
				
			}

			@Override
			public void mouseExited(MouseEvent e) {
				if(isButtonPressed) {
					try {
						Robot r = new Robot();
						r.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
					} catch (AWTException e1) {
						e1.printStackTrace();
					}
				}
			}
        	
        });
		
        MenuLatest = new JButton();
        MenuLatest.setText(">>"); 
        MenuLatest.setToolTipText("Last Move");
        MenuLatest.setBounds(MenuNext.getX()+MenuNext.getWidth()+5, 545, MenuNext.getWidth(), 40);
        MenuLatest.setFocusable(false);
        MenuLatest.setFont(new Font("",Font.PLAIN, 18));
        MenuLatest.setBackground(Color.DARK_GRAY);
        MenuLatest.setForeground(Color.white);
        MenuLatest.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				
				if(!CellIsEmpty(0, 1)) {
				
					int Row = PullList.getRowCount()-1;
					int Cell = 2;
					
					while(CellIsEmpty(Row, Cell)) {
						if(Cell==1) {
							Row--;
							Cell = 2;
						} else {
							Cell--;
						}
					}
					
					PullList.changeSelection(Row, Cell, false, false);
				
				}
			}
			
		});
        
		timerTextField = new JTextField(15);
		timerTextField.setText("00:00:00:000");
		timerTextField.setBounds(10, 10, 262, 55);
		timerTextField.setToolTipText("Your Total Thinking Time");
		timerTextField.setBackground(Color.DARK_GRAY);
		timerTextField.setForeground(Color.white);
        timerTextField.setEnabled(false);
        timerTextField.setFont(new Font("",Font.PLAIN, 25));
        
        timer = new Timer(1, new TimerListener());
        startTime = System.currentTimeMillis();
        
        Bg.add(timerTextField);
        Bg.add(MenuFirst);
		Bg.add(MenuLatest);
        Bg.add(MenuLast);
		Bg.add(MenuNext);
		Bg.add(ScrollPane);

		addLine();
		
		frame.add(Bg);
	}
	
	public static void NextButtonAction() {
		
		if(PullList.getSelectedRow()==-1) {
			PullList.changeSelection(-1, 2, false, false);
		}
		
		if(PullList.getSelectedColumn()==2) {
			if(!CellIsEmpty(PullList.getSelectedRow()+1, 1)) {
				PullList.changeSelection(PullList.getSelectedRow()+1, 1, false, false);
			}
		} else {
			if(!CellIsEmpty(PullList.getSelectedRow(), 2)) {
				PullList.changeSelection(PullList.getSelectedRow(), 2, false, false);
			}
		}
		
	}
	
	public static void LastButtonAction() {
		
		if(PullList.getSelectedRow()==-1) {
			
			int Row = PullList.getRowCount()-1;
			int Cell = 2;
			
			while(CellIsEmpty(Row, Cell)) {
				if(Cell==1) {
					Row--;
					Cell = 2;
				} else {
					Cell--;
				}
			}
			
			PullList.changeSelection(Row, Cell, false, false);
			
		} else {
		
			if(PullList.getSelectedColumn()<2) {
				if(!CellIsEmpty(PullList.getSelectedRow()-1, 2)) {
					PullList.changeSelection(PullList.getSelectedRow()-1, 2, false, false);
				}
			} else {
				int Row = PullList.getSelectedRow();
				int Cell = 1;
				
				while(CellIsEmpty(Row, Cell)) {
					if(Cell==1) {
						Row--;
						Cell = 2;
					} else {
						Cell--;
					}
				}
				
				PullList.changeSelection(Row, Cell, false, false);
			}
		
		}
		
	}
	
	private static boolean CellIsEmpty(int row, int cell) {
		
		try {
		
			if(PullList.getValueAt(row, cell).equals("")) {
				return true;
			}
			
		} catch (ArrayIndexOutOfBoundsException e) {
			return true;
		}
		
		return false;
	}
	
	private static void startTimer() {
	    String timeString = timerTextField.getText();
	    String[] timeParts = timeString.split(":");
	    if (timeParts.length >= 3) {
	        long hours = Long.parseLong(timeParts[0]);
	        long minutes = Long.parseLong(timeParts[1]);
	        long seconds = Long.parseLong(timeParts[2]);
	        long milliseconds = 0;
	        if (timeParts.length == 4) {
	            milliseconds = Long.parseLong(timeParts[3]);
	        }
	        
	        long totalTimeInMillis = (hours * 3600000) + (minutes * 60000) + (seconds * 1000) + milliseconds;
	        
	        startTime = System.currentTimeMillis() - totalTimeInMillis;
	        timer.start();
	    }
	}

    private static void stopTimer() {
        timer.stop();
    }
    
    private static void resetTimer() {
        startTime = System.currentTimeMillis();
        timerTextField.setText(formatTime(System.currentTimeMillis()));
    }
    
    private static String formatTime(long milliseconds) {
        long elapsedTime = milliseconds - startTime;
        long hours = elapsedTime / 3600000;
        long minutes = (elapsedTime % 3600000) / 60000;
        long seconds = (elapsedTime % 60000) / 1000;
        long millis = elapsedTime % 1000;

        return String.format("%02d:%02d:%02d:%03d", hours, minutes, seconds, millis);
    }

    public static class TimerListener implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            timerTextField.setText(formatTime(System.currentTimeMillis()));
        }
    }
	
	public static void showMenu() {
		WindowCompsActivated(false);
		MenuPanel.setVisible(true);
		ScrollPane.getVerticalScrollBar().setEnabled(false);
	}
	
	public static void WindowCompsActivated(boolean Activated) {
		
		PullList.setEnabled(Activated);
		MenuFirst.setEnabled(Activated);
		MenuLatest.setEnabled(Activated);
		MenuLast.setEnabled(Activated);
		MenuNext.setEnabled(Activated);
		
	}
	
	public static void killMenu() {
		WindowCompsActivated(true);
		MenuPanel.setVisible(false);
		ScrollPane.getVerticalScrollBar().setEnabled(true);
	}
	
	public static void showEndGameMenu(String Text) {
		EndGamePanel.setVisible(true);
		inEndGameMenu = true;
		MenuVisible = true;
		ScrollPane.getVerticalScrollBar().setEnabled(false);
		TitleLabel.setText(Text);
		
		GameStopped = true;
		stopTimer();
	}
	
	public static void setUserInput(boolean Toggle) {
		GameStopped = !Toggle;
		inEndGameMenu = !Toggle;
		MenuVisible = !Toggle;
	}
	
	public static void hideEndGameMenu() {
		EndGamePanel.setVisible(false);
		inEndGameMenu = false;
		MenuVisible = false;
		ScrollPane.getVerticalScrollBar().setEnabled(true);
		FirstMove = true;
	}
	
	public static void CreateEndGameMenu(JFrame frame) {
		
		Border emptyBorder = BorderFactory.createRaisedBevelBorder();
		
		EndGamePanel = new JPanel();
		EndGamePanel.setBounds(0, 0, frame.getWidth(), frame.getHeight());
		EndGamePanel.setBackground(new Color(0,0,0,150));
		EndGamePanel.setLayout(null);
		
		JPanel Background = new JPanel(); 
		Background.setBackground(new Color(200, 200, 200));
		Background.setSize(500, 300);
		Background.setLocation(EndGamePanel.getWidth()/2-Background.getWidth()/2, EndGamePanel.getHeight()/2-Background.getHeight()/2);
		Background.setBorder(emptyBorder);
		Background.setLayout(null);
		
		TitleLabel = new JLabel();
		TitleLabel.setBounds(183, 25, 135, 55);
		TitleLabel.setFont(new Font("",Font.BOLD, 25));
		TitleLabel.setForeground(new Color(140,100,50));
		
		JLabel InfoLabel = new JLabel("<html>Statistics about the game.<br> "
				+ "A rating of players in general and for this game.<br>"
				+ "Number of games played and won.<br>"
				+ "Duration of the game and average duration of your moves.");
		InfoLabel.setFont(new Font("",Font.PLAIN, 15));
		InfoLabel.setBackground(new Color(140,100,100));
		InfoLabel.setBounds(0, 75, 600, 150);
		
		JButton Restart = new JButton();
		Restart.setBorder(emptyBorder);
		Restart.setText("Continue");
		Restart.setBounds(25+210+25, 225, 210, 50);
		Restart.setFocusable(false);
		Restart.setFont(new Font("",Font.PLAIN, 18));
		Restart.setBackground(new Color(140,100,50));
		Restart.setForeground(Color.white);
		Restart.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				hideEndGameMenu();
				killMenu();
				DeactivateInput = true;
			}
			
		});
		
		JButton Exit = new JButton();
		Exit.setBorder(emptyBorder);
		Exit.setText("Restart");
		Exit.setBounds(25, 225, 210, 50);
		Exit.setFocusable(false);
		Exit.setFont(new Font("",Font.PLAIN, 18));
		Exit.setBackground(new Color(140,100,50));
		Exit.setForeground(Color.white);
		Exit.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				RestartGame();
			}
			
		});

		Background.add(TitleLabel);
		Background.add(InfoLabel);
		Background.add(Restart);
		Background.add(Exit);
		
		EndGamePanel.add(Background);

		EndGamePanel.setVisible(false);
		frame.add(EndGamePanel);
	}
	
	public static void RestartGame() {

		GameEnd = false;
		DefaultColors();
		hideEndGameMenu();
		killMenu();
		MenuVisible = false;
		DeactivateInput = false;
		ScrollPane.getVerticalScrollBar().setEnabled(true);
		
		ResetFigures();
		
		tableModel.setRowCount(0);
		addLine();
		switchBool = true;
		
		FirstMove = true;
		stopTimer();
		resetTimer();
		GameStopped = false;
		
	}
	
	public static void CreateMenu(JFrame frame) {
		
		Border emptyBorder = BorderFactory.createRaisedBevelBorder();
		
		MenuPanel = new JPanel();
		MenuPanel.setBounds(0, 0, frame.getWidth(), frame.getHeight());
		MenuPanel.setBackground(new Color(0,0,0,150));
		MenuPanel.setLayout(null);
		
		JButton Continue = new JButton();
		Continue.setBorder(emptyBorder);
		Continue.setText("Continue");
		Continue.setBounds(MenuPanel.getWidth() / 2 - 175, 125, 350, 50);
		Continue.setFocusable(false);
		Continue.setFont(new Font("",Font.PLAIN, 18));
		Continue.setBackground(new Color(140,100,50));
		Continue.setForeground(Color.white);
		Continue.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				killMenu();
				MenuVisible = !MenuVisible;
			}
			
		});
		
		MenuPanel.add(Continue);
		
		JButton Restart = new JButton();
		Restart.setBorder(emptyBorder);
		Restart.setText("Restart");
		Restart.setBounds(MenuPanel.getWidth() / 2 - 175, 225, 350, 50);
		Restart.setFocusable(false);
		Restart.setFont(new Font("",Font.PLAIN, 18));
		Restart.setBackground(new Color(140,100,50));
		Restart.setForeground(Color.white);
		Restart.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				RestartGame();
			}
			
		});
		
		MenuPanel.add(Restart);
		
		JButton Settings = new JButton();
		Settings.setBorder(emptyBorder);
		Settings.setText("Settings");
		Settings.setBounds(MenuPanel.getWidth() / 2 - 175, 325, 350, 50);
		Settings.setFocusable(false);
		Settings.setFont(new Font("",Font.PLAIN, 18));
		Settings.setBackground(new Color(140,100,50));
		Settings.setForeground(Color.white);
		Settings.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				
			}
			
		});
		
		MenuPanel.add(Settings);
		
		JButton Exit = new JButton();
		Exit.setBorder(emptyBorder);
		Exit.setText("Exit");
		Exit.setBounds(MenuPanel.getWidth() / 2 - 175, 425, 350, 50);
		Exit.setFocusable(false);
		Exit.setFont(new Font("",Font.PLAIN, 18));
		Exit.setBackground(new Color(140,100,50));
		Exit.setForeground(Color.white);
		Exit.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				System.exit(0);
			}
			
		});
		
		MenuPanel.add(Exit);
		
		MenuPanel.setVisible(false);
		frame.add(MenuPanel);
	}
	
	public static int[] getField(JLabel Obj, int CalX, int CalY, boolean useCalc) {
		
		int PosX = Obj.getX();
		int PosY = Obj.getY();
		
		if(useCalc) {
			PosX = CalX;
			PosY = CalY;
		}
		
		int i = 0;
		int[] output = {PosY, PosX};
		
		int[] FieldLocationsX = new int[8];
		int[] FieldLocationsY = new int[8];
		
		for(int x = 0; x < 8; x ++) {
			for(int y = 0; y < 8; y ++) {
				FieldLocationsY[y] = y * 75;
			}
			FieldLocationsX[x] = x * 75 + 5;
		}
		 
		while(PosX!=FieldLocationsX[i]) {
			i++;
		}
		output[0]=i+1;
		
		i = 0;
		while(PosY!=FieldLocationsY[i]) {
			i++;
		}
		output[1]=8-i;
		
		return output;
		
	}
	
	public static void setField(JLabel Obj, int wantedFieldX, int wantedFieldY) {
		wantedFieldX--;
		Obj.setBounds(wantedFieldX*75+5,(8-wantedFieldY)*75, 70, 70);
		
	}
	
	public static boolean checkForWhiteCheck(JLabel Obj, int X, int Y) {
		char[][] Game2D = new char[8][8];
		
		for(int y = 0; y < 8; y ++) {
			for(int x = 0; x < 8; x ++) {
				Game2D[x][7-y] = PieceNameConv(x+1, y+1);
			}
		}
		
		OverwriteWithFutureObjPos(Obj, Game2D, X, Y);
		
		if (canBlackPawnCaptureWhiteKing(Game2D) || canBlackRookCaptureWhiteKing(Game2D) || canWhiteKingBeCapturedByBlackKing(Game2D) || canBlackKnightCaptureWhiteKing(Game2D) || canBlackBishopCaptureWhiteKing(Game2D) || canBlackQueenCaptureWhiteKing(Game2D)) {
		    return true;
		}
		
		return false;
	}
	
	public static boolean canBlackQueenCaptureWhiteKing(char[][] game2D) {
	    int[][] directions = { {1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1} };
	    
	    int kingX = -1;
	    int kingY = -1;
	    for (int y = 0; y < 8; y++) {
	        for (int x = 0; x < 8; x++) {
	            if (game2D[x][y] == 'K') {
	                kingX = x;
	                kingY = y;
	                break;
	            }
	        }
	    }
	    
	    for (int[] direction : directions) {
	        int newX = kingX + direction[0];
	        int newY = kingY + direction[1];
	        
	        while (newX >= 0 && newX < 8 && newY >= 0 && newY < 8) {
	            if (game2D[newX][newY] == 'q') {
	                return true;
	            } else if (game2D[newX][newY] != ' ' && game2D[newX][newY] != '/') {
	                break;
	            }

	            newX += direction[0];
	            newY += direction[1];
	        }
	    }

	    return false;
	}
	
	public static boolean canBlackBishopCaptureWhiteKing(char[][] game2D) {
	    int[][] directions = { {1, 1}, {1, -1}, {-1, 1}, {-1, -1} };
	    
	    int kingX = -1;
	    int kingY = -1;
	    for (int y = 0; y < 8; y++) {
	        for (int x = 0; x < 8; x++) {
	            if (game2D[x][y] == 'K') {
	                kingX = x;
	                kingY = y;
	                break;
	            }
	        }
	    }
	    
	    for (int[] direction : directions) {
	        int newX = kingX + direction[0];
	        int newY = kingY + direction[1];
	        
	        if (newX >= 0 && newX < 8 && newY >= 0 && newY < 8 && game2D[newX][newY] == 'r') {
	            return true;
	        }
	        
	        while (newX >= 0 && newX < 8 && newY >= 0 && newY < 8) {
	            if (game2D[newX][newY] != '/') {
	                break;
	            }
	            
	            newX += direction[0];
	            newY += direction[1];

	            if (newX >= 0 && newX < 8 && newY >= 0 && newY < 8 && game2D[newX][newY] == 'r') {
	                return true;
	            }
	        }
	    }

	    return false;
	}
	
	public static boolean canBlackKnightCaptureWhiteKing(char[][] game2D) {
	    int[][] knightMoves = { {2, 1}, {1, 2}, {-1, 2}, {-2, 1}, {-2, -1}, {-1, -2}, {1, -2}, {2, -1} };
	    
	    int kingX = -1;
	    int kingY = -1;
	    for (int y = 0; y < 8; y++) {
	        for (int x = 0; x < 8; x++) {
	            if (game2D[x][y] == 'K') {
	                kingX = x;
	                kingY = y;
	                break;
	            }
	        }
	    }
	    
	    for (int[] move : knightMoves) {
	        int newX = kingX + move[0];
	        int newY = kingY + move[1];
	        
	        if (newX >= 0 && newX < 8 && newY >= 0 && newY < 8 && game2D[newX][newY] == 'h') {
	            return true;
	        }
	    }

	    return false;
	}
	
	public static boolean canWhiteKingBeCapturedByBlackKing(char[][] game2D) {
	    int[][] directions = { {1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {1, -1}, {-1, 1}, {-1, -1} };
	    
	    int kingX = -1;
	    int kingY = -1;
	    for (int y = 0; y < 8; y++) {
	        for (int x = 0; x < 8; x++) {
	            if (game2D[x][y] == 'k') {
	                kingX = x;
	                kingY = y;
	                break;
	            }
	        }
	    }
	    
	    for (int[] direction : directions) {
	        int newX = kingX + direction[0];
	        int newY = kingY + direction[1];
	        
	        if (newX >= 0 && newX < 8 && newY >= 0 && newY < 8) {
	            if (game2D[newX][newY] == 'K') {
	                return true;
	            }
	        }
	    }

	    return false;
	}
	
	public static boolean canBlackRookCaptureWhiteKing(char[][] game2D) {
	    int[][] directions = { {1, 0}, {-1, 0}, {0, 1}, {0, -1} };
	    
	    for (int y = 0; y < 8; y++) {
	        for (int x = 0; x < 8; x++) {
	            if (game2D[x][y] == 't') {
	                for (int[] direction : directions) {
	                    int newX = x + direction[0];
	                    int newY = y + direction[1];

	                    while (newX >= 0 && newX < 8 && newY >= 0 && newY < 8) {
	                        if (game2D[newX][newY] == 'K') {
	                            return true;
	                        } else if (game2D[newX][newY] != '/') {
	                            break;
	                        }

	                        newX += direction[0];
	                        newY += direction[1];
	                    }
	                }
	            }
	        }
	    }

	    return false;
	}
	
	public static boolean canBlackPawnCaptureWhiteKing(char[][] game2D) {
	    int[][] directions = { {1, -1}, {-1, -1} };
	    
	    for (int y = 0; y < 8; y++) {
	        for (int x = 0; x < 8; x++) {
	            if (game2D[x][y] == 'f') {
	                for (int[] direction : directions) {
	                    int newX = x + direction[0];
	                    int newY = y + direction[1];

	                    if (newX >= 0 && newX < 8 && newY >= 0 && newY < 8 && game2D[newX][newY+2] == 'K') {
	                        return true;
	                    }
	                }
	            }
	        }
	    }

	    return false;
	}
	
	public static void ResetFigures() {
		
		WhiteFarmer1.setVisible(true);
		WhiteFarmer2.setVisible(true);
		WhiteFarmer3.setVisible(true);
		WhiteFarmer4.setVisible(true);
		WhiteFarmer5.setVisible(true);
		WhiteFarmer6.setVisible(true);
		WhiteFarmer7.setVisible(true);
		WhiteFarmer8.setVisible(true);
		
		WhiteHorse1.setVisible(true);
		WhiteHorse2.setVisible(true);
		WhiteTower1.setVisible(true);
		WhiteTower2.setVisible(true);
		WhiteRunner1.setVisible(true);
		WhiteRunner2.setVisible(true);
		WhiteQueen.setVisible(true);
		WhiteKing.setVisible(true);

		BlackFarmer1.setVisible(true);
		BlackFarmer2.setVisible(true);
		BlackFarmer3.setVisible(true);
		BlackFarmer4.setVisible(true);
		BlackFarmer5.setVisible(true);
		BlackFarmer6.setVisible(true);
		BlackFarmer7.setVisible(true);
		BlackFarmer8.setVisible(true);
		
		BlackHorse1.setVisible(true);
		BlackHorse2.setVisible(true);
		BlackTower1.setVisible(true);
		BlackTower2.setVisible(true);
		BlackRunner1.setVisible(true);
		BlackRunner2.setVisible(true);
		BlackQueen.setVisible(true);
		BlackKing.setVisible(true);
		
		setField(WhiteFarmer1, 1, 2);
		setField(WhiteFarmer2, 2, 2);
		setField(WhiteFarmer3, 3, 2);
		setField(WhiteFarmer4, 4, 2);
		setField(WhiteFarmer5, 5, 2);
		setField(WhiteFarmer6, 6, 2);
		setField(WhiteFarmer7, 7, 2);
		setField(WhiteFarmer8, 8, 2);
		
		setField(WhiteHorse1, 2, 1);
		setField(WhiteHorse2, 7, 1);
		setField(WhiteTower1, 1, 1);
		setField(WhiteTower2, 8, 1);
		setField(WhiteRunner1, 6, 1);
		setField(WhiteRunner2, 3, 1);
		setField(WhiteQueen, 4, 1);
		setField(WhiteKing, 5, 1);
		
		setField(BlackFarmer1, 1, 7);
		setField(BlackFarmer2, 2, 7);
		setField(BlackFarmer3, 3, 7);
		setField(BlackFarmer4, 4, 7);
		setField(BlackFarmer5, 5, 7);
		setField(BlackFarmer6, 6, 7);
		setField(BlackFarmer7, 7, 7);
		setField(BlackFarmer8, 8, 7);
		
		setField(BlackHorse1, 2, 8);
		setField(BlackHorse2, 7, 8);
		setField(BlackTower1, 1, 8);
		setField(BlackTower2, 8, 8);
		setField(BlackRunner1, 6, 8);
		setField(BlackRunner2, 3, 8);
		setField(BlackQueen, 4, 8);
		setField(BlackKing, 5, 8);
	}
	
	private static void OverwriteWithFutureObjPos(JLabel Obj, char[][] Game2d, int x, int y) {
		
		Game2d[getField(Obj, x, y, true)[0]-1][8-getField(Obj, x, y, true)[1]] = getCharNameAt(Obj);
		
	}
	
	public static char getCharNameAt(JLabel Obj) {
		
		if(Obj == WhiteFarmer1 || Obj == WhiteFarmer2 || Obj == WhiteFarmer3 || Obj == WhiteFarmer4 || Obj == WhiteFarmer5 || Obj == WhiteFarmer6 || Obj == WhiteFarmer7 || Obj == WhiteFarmer8) {
			return 'F';
		}
		
		if(Obj == WhiteTower1 || Obj == WhiteTower2) {
			return 'T';
		}
		
		if(Obj == WhiteRunner1 || Obj == WhiteRunner2) {
			return 'R';
		}
		
		if(Obj == WhiteHorse1 || Obj == WhiteHorse2) {
			return 'H';
		}
		
		if(Obj == WhiteQueen) {
			return 'Q';
		}
		
		if(Obj == WhiteKing) {
			return 'K';
		}
		
		if(Obj == BlackFarmer1 || Obj == BlackFarmer2 || Obj == BlackFarmer3 || Obj == BlackFarmer4 || Obj == BlackFarmer5 || Obj == BlackFarmer6 || Obj == BlackFarmer7 || Obj == BlackFarmer8) {
			return 'f';
		}
		
		if(Obj == BlackTower1 || Obj == BlackTower2) {
			return 't';
		}
		
		if(Obj == BlackRunner1 || Obj == BlackRunner2) {
			return 'r';
		}
		
		if(Obj == BlackHorse1 || Obj == BlackHorse2) {
			return 'h';
		}
		
		if(Obj == BlackQueen) {
			return 'q';
		}
		
		if(Obj == BlackKing) {
			return 'k';
		}
		
		System.err.println("FIGURE NOT FOUND !");
		
		return '/';
	}

	private static char PieceNameConv(int x, int y) {
		
		String Piece = getPieceNameAt(x, y);
		
		if(Piece.length()>2) {
			Piece = Piece.substring(0, 2);
		}
		
		if(Piece.equals("BF")) {
			return 'f';
		}
		
		if(Piece.equals("WF")) {
			return 'F';
		}

		if(Piece.equals("BT")) {
			return 't';
		}

		if(Piece.equals("BH")) {
			return 'h';
		}
		
		if(Piece.equals("BR")) {
			return 'r';
		}
		
		if(Piece.equals("WT")) {
			return 'T';
		}

		if(Piece.equals("WH")) {
			return 'H';
		}
		
		if(Piece.equals("WR")) {
			return 'R';
		}
		
		if(Piece.equals("BQ")) {
			return 'q';
		}

		if(Piece.equals("BK")) {
			return 'k';
		}

		if(Piece.equals("WQ")) {
			return 'Q';
		}

		if(Piece.equals("WK")) {
			return 'K';
		}
		
		return '/';
	}
	
	public static void DrawAlMarks() {
		
		DefaultColors();
		
		int[][] Fields = ChessAlMoves();
		
		int x = Fields[1][1]-1;
		int y = 9-Fields[1][0]-1;
		
		int LX = Fields[0][1]-1;
		int LY = 9-Fields[0][0]-1;
		
		if(x<0) {
			x=0;
		}
		if(y<0) {
			y=0;
		}
		
		if(LX<0) {
			LX=0;
		}
		if(LY<0) {
			LY=0;		
		}

		chessField[x][y].setBackground(new Color(chessField[x][y].getBackground().getRed(), chessField[x][y].getBackground().getGreen() + 75, chessField[x][y].getBackground().getBlue()));
		chessField[LX][LY].setBackground(new Color(chessField[LX][LY].getBackground().getRed(), chessField[LX][LY].getBackground().getGreen() + 75, chessField[LX][LY].getBackground().getBlue()));
		
		UpdateAllFigures();
	}
	
	public static void drawGreenFields(JLabel Obj, int lastX, int lastY) {
		
		DefaultColors();
		
		int x = getField(Obj, 0, 0, false)[0]-1;
		int y = 9-getField(Obj, 0, 0, false)[1]-1;
		
		int LX = getField(Obj, lastX, lastY, true)[0]-1;
		int LY = 9-getField(Obj, lastX, lastY, true)[1]-1;
		
		chessField[x][y].setBackground(new Color(chessField[x][y].getBackground().getRed(), chessField[x][y].getBackground().getGreen() + 75, chessField[x][y].getBackground().getBlue()));
		chessField[LX][LY].setBackground(new Color(chessField[LX][LY].getBackground().getRed(), chessField[LX][LY].getBackground().getGreen() + 75, chessField[LX][LY].getBackground().getBlue()));
		
		int X = Obj.getX();
		int Y = Obj.getY();
		
		Obj.setLocation(0, 0);
		Obj.setLocation(X, Y);
		
	}
	
	public static void drawFieldDots(JLabel Obj) {
		
		int TempX = getField(Obj, 0, 0, false)[0]-1;
		int TempY = 9-getField(Obj, 0, 0, false)[1]-1;
		
		Color ColorCopy = new Color(chessField[TempX][TempY].getBackground().getRed()+100, chessField[TempX][TempY].getBackground().getGreen()+100, chessField[TempX][TempY].getBackground().getBlue());
		
		int FieldX = getField(Obj, 0, 0, false)[0];
		int FieldY = getField(Obj, 0, 0, false)[1];
		
		if(Obj==WhiteFarmer1||Obj==WhiteFarmer2||Obj==WhiteFarmer3||Obj==WhiteFarmer4||Obj==WhiteFarmer5||Obj==WhiteFarmer6||Obj==WhiteFarmer7||Obj==WhiteFarmer8) {
			
			char[][] possibleFields = new char[10][10];
			
			for(int i = 0; i < 9; i ++) {
				for(int j = 0; j < 9; j ++) {
					possibleFields[i][j] = '0';
				}
			}
			
			if(CheckIfEnemyFigureOnCoord(FieldX-1, FieldY+1, true)) {
				possibleFields[FieldX-1][FieldY+1] = '1';
			}
				
			if(CheckIfEnemyFigureOnCoord(FieldX+1, FieldY+1, true)) {
				possibleFields[FieldX+1][FieldY+1] = '1';
			}
				
			if(getPieceAt(FieldX, FieldY+1, true)==null) {
				possibleFields[FieldX][FieldY+1] = '1';
				
				if(getPieceAt(FieldX, FieldY+2, true)==null&&FieldY==2) {
					possibleFields[FieldX][FieldY+2] = '1';
				}
			}
			
			for(int y = 0; y < 9; y ++) {
				for(int x = 0; x < 9; x ++) {
					
					if(possibleFields[x][y]=='1') {
						ColorCopy = new Color(chessField[x-1][y].getBackground().getRed()+100, chessField[x-1][y].getBackground().getGreen()+100, chessField[x-1][y].getBackground().getBlue());
						chessField[x-1][8-y].setBackground(ColorCopy);
					}
					
				}
			}
			
			
			UpdateObj(Obj);
			return;
		}
		
		if (Obj == WhiteTower1 || Obj == WhiteTower2) {
		    char[][] possibleFields = new char[10][10];

		    for (int i = 0; i < 9; i++) {
		        for (int j = 0; j < 9; j++) {
		            possibleFields[i][j] = '0';
		        }
		    }

		    for (int dx = -1; dx <= 1; dx++) {
		        for (int dy = -1; dy <= 1; dy++) {
		            if ((dx == 0 && dy != 0) || (dx != 0 && dy == 0)) {
		                int newX = FieldX + dx;
		                int newY = FieldY + dy;

		                while (newX >= 1 && newX <= 8 && newY >= 1 && newY <= 8) {
		                    if (getPieceAt(newX, newY, true) != null) {
		                        if (CheckIfEnemyFigureOnCoord(newX, newY, true)) {
		                            possibleFields[newX][newY] = '1';
		                        }
		                        break;
		                    } else {
		                        possibleFields[newX][newY] = '1';
		                    }

		                    newX += dx;
		                    newY += dy;
		                }
		            }
		        }
		    }

		    possibleFields[FieldX][FieldY] = '0';

		    for (int y = 1; y <= 8; y++) {
		        for (int x = 1; x <= 8; x++) {
		            if (possibleFields[x][y] == '1') {
		                Color copyColor = new Color(chessField[x - 1][8 - y].getBackground().getRed() + 100,
		                                            chessField[x - 1][8 - y].getBackground().getGreen() + 100,
		                                            chessField[x - 1][8 - y].getBackground().getBlue());
		                							chessField[x - 1][8 - y].setBackground(copyColor);
		            }
		        }
		    }

		    UpdateObj(Obj);
		    return;
		}
		
		if (Obj == WhiteRunner1 || Obj == WhiteRunner2) {
			char[][] possibleFields = new char[10][10];
			
			for(int i = 0; i < 9; i ++) {
				for(int j = 0; j < 9; j ++) {
					possibleFields[i][j] = '0';
				}
			}
			
			FieldX = getField(Obj, 0, 0, false)[0];
			FieldY = getField(Obj, 0, 0, false)[1];
			
			int FieldXC = FieldX - 1;
			int FieldYC = FieldY + 1;
			
		    while (FieldXC > 0 && FieldYC < 9) {
		        possibleFields[FieldXC-1][FieldYC] = '1';
		        
				if(getPieceAt(FieldXC, FieldYC, true)!=null) {
					if(!CheckIfEnemyFigureOnCoord(FieldXC, FieldYC, true)) {
						
						possibleFields[FieldXC-1][FieldYC] = '0';
						break;
						
						} else {
							break;
						}
					
					}

		        FieldXC--;
		        FieldYC++;
		    }
		    
			FieldXC = FieldX + 1;
			FieldYC = FieldY + 1;

			while (FieldXC < 9 && FieldYC < 9) {
			    possibleFields[FieldXC-1][FieldYC] = '1';
			    
			    if (getPieceAt(FieldXC, FieldYC, true) != null) {
			        if (!CheckIfEnemyFigureOnCoord(FieldXC, FieldYC, true)) {
			            possibleFields[FieldXC-1][FieldYC] = '0';
			            break;
			        } else {
			            break;
			        }
			    }
			    
			    FieldXC++;
			    FieldYC++;
			}
			
			FieldXC = FieldX - 1;
			FieldYC = FieldY - 1;

			while (FieldXC > 0 && FieldYC > 0) {
			    possibleFields[FieldXC-1][FieldYC] = '1';
			    
			    if (getPieceAt(FieldXC, FieldYC, true) != null) {
			        if (!CheckIfEnemyFigureOnCoord(FieldXC, FieldYC, true)) {
			            possibleFields[FieldXC-1][FieldYC] = '0';
			            break;
			        } else {
			            break;
			        }
			    }
			    
			    FieldXC--;
			    FieldYC--;
			}
			
			FieldXC = FieldX + 1;
			FieldYC = FieldY - 1;

			while (FieldXC < 9 && FieldYC > 0) {
			    possibleFields[FieldXC-1][FieldYC] = '1';
			    
			    if (getPieceAt(FieldXC, FieldYC, true) != null) {
			        if (!CheckIfEnemyFigureOnCoord(FieldXC, FieldYC, true)) {
			            possibleFields[FieldXC-1][FieldYC] = '0';
			            break;
			        } else {
			            break;
			        }
			    }
			    
			    FieldXC++;
			    FieldYC--;
			}
			
			possibleFields[FieldX-1][FieldY] = '0';
			
			for(int y = 0; y < 9; y ++) {
				for(int x = 0; x < 9; x ++) {
					if(possibleFields[x][y]=='1') {
						ColorCopy = new Color(chessField[x][8-y].getBackground().getRed()+100, chessField[x][8-y].getBackground().getGreen()+100, chessField[x][8-y].getBackground().getBlue());
						chessField[x][8-y].setBackground(ColorCopy);
					}
					
				}
			}
			
			UpdateObj(Obj);
			return;
		}
		
		if(Obj==WhiteHorse1||Obj==WhiteHorse2) {

			char[][] possibleFields = new char[10][10];

			int[] dx = { -1, -2, -2, -1, 1, 2, 2, 1 };
			int[] dy = { -2, -1, 1, 2, 2, 1, -1, -2 };

			for (int i = 0; i < 8; i++) {
			    int newX = FieldX + dx[i];
			    int newY = FieldY + dy[i];
			    
			    if (newX > 0 && newX < 9 && newY > 0 && newY < 9) {
			    	
			    	
			    	if(getPieceAt(newX, newY, true) != null) {
			    		if (CheckIfEnemyFigureOnCoord(newX, newY, true)) {
			    			possibleFields[newX-1][newY] = '1';
			    		}
			    	} else {
		    			possibleFields[newX-1][newY] = '1';
			    	}
			    }
			    
			}

			possibleFields[FieldX][FieldY] = '0';

			for (int y = 0; y < 9; y++) {
			    for (int x = 0; x < 9; x++) {
			        if (possibleFields[x][y] == '1') {
			            ColorCopy = new Color(chessField[x][8 - y].getBackground().getRed() + 100, chessField[x][8 - y].getBackground().getGreen() + 100, chessField[x][8 - y].getBackground().getBlue());
			            chessField[x][8 - y].setBackground(ColorCopy);
			        }
			    }
			}
			
			UpdateObj(Obj);
			return;
		}
		
		if(Obj==WhiteKing) {
			char[][] possibleFields = new char[10][10];
			
			int[] dx = { -1, -1, -1, 0, 0, 1, 1, 1 };
			int[] dy = { -1, 0, 1, -1, 1, -1, 0, 1 };

			for (int i = 0; i < 8; i++) {
			    int newX = FieldX + dx[i];
			    int newY = FieldY + dy[i];
			    
			    //TODO
			    if (newX > 0 && newX < 9 && newY > 0 && newY < 9) {
			    	if(getPieceAt(newX, newY, true) != null) {
			    		if (CheckIfEnemyFigureOnCoord(newX, newY, true)) {
			    			possibleFields[newX][newY] = '1';
			    		}
			    	} else {
		    			possibleFields[newX][newY] = '1';
			    	}
			    }
			}

			possibleFields[FieldX][FieldY] = '0';

			for (int y = 1; y <= 8; y++) {
			    for (int x = 1; x <= 8; x++) {
			        if (possibleFields[x][y] == '1') {
			            ColorCopy = new Color(chessField[x-1][8 - y].getBackground().getRed() + 100, chessField[x-1][8 - y].getBackground().getGreen() + 100, chessField[x-1][8 - y].getBackground().getBlue());
			            chessField[x-1][8 - y].setBackground(ColorCopy);
			        }
			    }
			}
			
			UpdateObj(Obj);
			return;
		}
		
		if(Obj==WhiteQueen) {

			char[][] possibleFields = new char[10][10];
			
			for (int dx = -1; dx <= 1; dx++) {
			    for (int dy = -1; dy <= 1; dy++) {
			        if (dx != 0 || dy != 0) {
			            int newX = FieldX + dx;
			            int newY = FieldY + dy;
			            
			            while (newX >= 1 && newX <= 8 && newY >= 1 && newY <= 8) {
			            	
			            	if(getPieceAt(newX, newY, true) != null) {
					    		if (CheckIfEnemyFigureOnCoord(newX, newY, true)) {
					    			possibleFields[newX][newY] = '1';
					    			break;
					    		} else {
					    			break;
					    		}
					    	} else {
				    			possibleFields[newX][newY] = '1';
					    	}
			                
			                newX += dx;
			                newY += dy;
			            }
			        }
			    }
			}
			
			int[] dx = { -1, -1, 1, 1 };
			int[] dy = { -1, 1, -1, 1 };

			for (int i = 0; i < 4; i++) {
			    int newX = FieldX + dx[i];
			    int newY = FieldY + dy[i];
			    
			    while (newX >= 1 && newX <= 8 && newY >= 1 && newY <= 8) {
			    	
			    	if(getPieceAt(newX, newY, true) != null) {
			    		if (CheckIfEnemyFigureOnCoord(newX, newY, true)) {
			    			possibleFields[newX][newY] = '1';
			    			break;
			    		} else {
			    			break;
			    		}
			    	} else {
		    			possibleFields[newX][newY] = '1';
			    	}
			        
			        newX += dx[i];
			        newY += dy[i];
			    }
			}

			possibleFields[FieldX][FieldY] = '0';

			for (int y = 1; y <= 8; y++) {
			    for (int x = 1; x <= 8; x++) {
			        if (possibleFields[x][y] == '1') {
			            ColorCopy = new Color(chessField[x-1][8 - y].getBackground().getRed() + 100, chessField[x-1][8 - y].getBackground().getGreen() + 100, chessField[x-1][8 - y].getBackground().getBlue());
			            chessField[x-1][8 - y].setBackground(ColorCopy);
			        }
			    }
			}
			
			UpdateObj(Obj);
			return;
		}
		
	}
	
	private static void UpdateObj(JLabel Obj) {
		
		int X = Obj.getX();
		int Y = Obj.getY();
		
		Obj.setLocation(0, 0);
		Obj.setLocation(X, Y);
		
	}
	
	public static void DefaultColors() {
		
		boolean white = true;
		
		for(int y = 0; y < 9; y ++) {
			
			for(int x = 0; x < 9; x ++) {
				
				if(white) {
					chessField[x][y].setBackground(new Color(140,100,50));
				} else {
					chessField[x][y].setBackground(Color.DARK_GRAY);
				}

				white = !white;
			}
			
		}
		
		UpdateAllFigures();
		
	}
	
	public static void drawErrorField(JFrame frame, JLabel Obj, int wantedX, int wantedY) {
		
		DefaultColors();
		
		int x = getField(Obj, 0, 0, false)[0]-1;
		int y = 9-getField(Obj, 0, 0, false)[1]-1;
		
		wantedX = wantedX / 75;
		wantedY = wantedY / 75;
		
		chessField[x][y].setBackground(new Color(chessField[x][y].getBackground().getRed() + 100, chessField[x][y].getBackground().getGreen(), chessField[x][y].getBackground().getBlue()));
		chessField[wantedX][wantedY].setBackground(new Color(chessField[wantedX][wantedY].getBackground().getRed() + 100, chessField[wantedX][wantedY].getBackground().getGreen(), chessField[wantedX][wantedY].getBackground().getBlue()));
		
		int X = Obj.getX();
		int Y = Obj.getY();
		
		Obj.setLocation(0, 0);
		Obj.setLocation(X, Y);
		
	}
	
	private static void UpdateAllFigures() {
		
		UpdateFigure(WhiteFarmer1);
		UpdateFigure(WhiteFarmer2);
		UpdateFigure(WhiteFarmer3);
		UpdateFigure(WhiteFarmer4);
		UpdateFigure(WhiteFarmer5);
		UpdateFigure(WhiteFarmer6);
		UpdateFigure(WhiteFarmer7);
		UpdateFigure(WhiteFarmer8);

		UpdateFigure(WhiteKing);
		UpdateFigure(WhiteQueen);
		UpdateFigure(WhiteTower1);
		UpdateFigure(WhiteRunner1);
		UpdateFigure(WhiteHorse1);
		UpdateFigure(WhiteKing);
		UpdateFigure(WhiteQueen);
		UpdateFigure(WhiteTower2);
		UpdateFigure(WhiteRunner2);
		UpdateFigure(WhiteHorse2);
		
		UpdateFigure(BlackFarmer1);
		UpdateFigure(BlackFarmer2);
		UpdateFigure(BlackFarmer3);
		UpdateFigure(BlackFarmer4);
		UpdateFigure(BlackFarmer5);
		UpdateFigure(BlackFarmer6);
		UpdateFigure(BlackFarmer7);
		UpdateFigure(BlackFarmer8);

		UpdateFigure(BlackKing);
		UpdateFigure(BlackQueen);
		UpdateFigure(BlackTower1);
		UpdateFigure(BlackRunner1);
		UpdateFigure(BlackHorse1);
		UpdateFigure(BlackKing);
		UpdateFigure(BlackQueen);
		UpdateFigure(BlackTower2);
		UpdateFigure(BlackRunner2);
		UpdateFigure(BlackHorse2);
		
	}

	private static void UpdateFigure(JLabel Obj) {
		
		int X = Obj.getX();
		int Y = Obj.getY();
		
		Obj.setLocation(0, 0);
		Obj.setLocation(X, Y);
		
	}
	
	public static MouseListener Position(JLabel Obj, JFrame frame) {
		
		int[] numbers = new int[8];
		
		for(int i = 0; i < 8; i ++) {
			
			numbers[i] = i*75;
			
		}
		
		MouseListener listener = new MouseListener() {
			ChessAlgorithm ChessAl = new ChessAlgorithm();

			@Override
			public void mouseClicked(MouseEvent e) {

				if(e.getButton()==1) {
					DefaultColors();
					
					if(LastClicked==Obj||LastClicked==null) {
						DotsActive = !DotsActive;
					} else {
						DotsActive = true;
					}
					
					if(DotsActive) {
						drawFieldDots(Obj);
					}
					
					LastClicked = Obj;
				}
			}

			@Override
			public void mousePressed(MouseEvent e) {
				if(e.getButton()==1) {
					LastSavedField[0] = Obj.getX();
					LastSavedField[1] = Obj.getY();
				}
			}

			@Override
			public void mouseReleased(MouseEvent e) {

				DefaultBorders();
				LayeredPane.add(Obj, Integer.valueOf(3));
				if(e.getButton()==1) {
					
					if(!MenuVisible&&!DeactivateInput) {
						
						PointerInfo a = MouseInfo.getPointerInfo();
						Point b = a.getLocation();
						
						int myXNumber = ((int) b.getX() - frame.getX()) - 45;
						int Xdistance = Math.abs(numbers[0] - myXNumber);
						int Xidx = 0;
						for(int c = 1; c < numbers.length; c++){
						    int cdistance = Math.abs(numbers[c] - myXNumber);
						    if(cdistance < Xdistance){
						        Xidx = c;
						        Xdistance = cdistance;
						    }
						}
						
						int theXNumber = numbers[Xidx];
						
						int myYNumber = ((int) b.getY() - frame.getY()) - 67;
						int Ydistance = Math.abs(numbers[0] - myYNumber);
						int Yidx = 0;
						for(int c = 1; c < numbers.length; c++){
						    int cdistance = Math.abs(numbers[c] - myYNumber);
						    if(cdistance < Ydistance){
						        Yidx = c;
						        Ydistance = cdistance;
						    }
						}
						
						int theYNumber = numbers[Yidx];

						if(!checkForWhiteCheck(Obj, theXNumber+5, theYNumber)) {
							
							if(checkObjMove(Obj, LastSavedField[0], LastSavedField[1], theXNumber+5, theYNumber)) {
							
								if(CheckIfLegalMove(Obj, theXNumber+5, theYNumber)) {
									
									DefaultColors();
									
									Obj.setBounds(theXNumber+5,theYNumber, 70, 70);
									
									if(Obj==WhiteFarmer1||Obj==WhiteFarmer2||Obj==WhiteFarmer3||Obj==WhiteFarmer4||Obj==WhiteFarmer5||Obj==WhiteFarmer6||Obj==WhiteFarmer7||Obj==WhiteFarmer8) {
										if(theYNumber==0) {
											DevelopWindow(frame, theXNumber+5, theYNumber);
										}
									}
									
									setUserInput(false);
									
									drawGreenFields(Obj, LastSavedField[0], LastSavedField[1]);
									
									overwriteLine(tableModel.getRowCount(), 1, getObj(Obj)+setAlphabeticName(getField(Obj, 0, 0, false)[0])+getField(Obj, 0, 0, false)[1]);
									
									OldFieldBuild = getFieldBuild();
									
									if(!WhiteQueen.isVisible()||!WhiteTower1.isVisible()||!WhiteTower2.isVisible()||!WhiteHorse1.isVisible()||!WhiteHorse2.isVisible()||!WhiteRunner1.isVisible()||!WhiteRunner2.isVisible()) {
										if(WhiteFarmer1.getY()==0||WhiteFarmer2.getY()==0||WhiteFarmer3.getY()==0||WhiteFarmer4.getY()==0||WhiteFarmer5.getY()==0||WhiteFarmer6.getY()==0||WhiteFarmer7.getY()==0||WhiteFarmer8.getY()==0) {
											AllowNextMove = false;
										} else {
											AllowNextMove = true;
										}
									}
									
								    Thread chessAlThread = new Thread(() -> {
										stopTimer();
										
								    	try {
								    		Thread.sleep(0);
								    		while(!AllowNextMove) {
												Thread.sleep(1500);
								    		}
										} catch (InterruptedException e1) {
											e1.printStackTrace();
										}
								    	
								        setChessAl(ChessAl);
									    DrawAlMarks();
									    
										setUserInput(true);
								        
								        if(FirstMove) {
											resetTimer();
											FirstMove = false;
										}
								        
								        checkForWhiteCheckmate();
										
										if(!GameEnd) {
											overwriteLine(tableModel.getRowCount(), 2, ChessAlLastMove());
											startTimer();
											addLine();
										} else {
											showEndGameMenu(Winner); //TODO Prüfen wer gewonnen hat bzw. ob draw
										}
								    });
								    
								    chessAlThread.start();
								
								} else {
									Obj.setBounds(LastSavedField[0], LastSavedField[1], 70, 70);
									if(theXNumber+5!=LastSavedField[0]||theYNumber!=LastSavedField[1]) {
										drawErrorField(frame, Obj, theXNumber+5, theYNumber);
										try {
											playInvalidMove();
										} catch (UnsupportedAudioFileException | IOException
												| LineUnavailableException e1) {
											e1.printStackTrace();
										}
									}
								}
								
							} else {
								Obj.setBounds(LastSavedField[0], LastSavedField[1], 70, 70);
								if(theXNumber+5!=LastSavedField[0]||theYNumber!=LastSavedField[1]) {
									drawErrorField(frame, Obj, theXNumber+5, theYNumber);
									try {
										playInvalidMove();
									} catch (UnsupportedAudioFileException | IOException
											| LineUnavailableException e1) {
										e1.printStackTrace();
									}
								}
							}
								
						} else {
							Obj.setBounds(LastSavedField[0], LastSavedField[1], 70, 70);
							if(theXNumber+5!=LastSavedField[0]||theYNumber!=LastSavedField[1]) {
								drawErrorField(frame, Obj, theXNumber+5, theYNumber);
								try {
									playInvalidMove();
								} catch (UnsupportedAudioFileException | IOException
										| LineUnavailableException e1) {
									e1.printStackTrace();
								}
							}
						}
						
					}
					
				}
				
			}

			@Override
			public void mouseEntered(MouseEvent e) {
				
			}

			@Override
			public void mouseExited(MouseEvent e) {
				
			}
			
		};
		
		return listener;
	}
	
	public static void checkForWhiteCheckmate() {
		
		ChessAlgorithm CA = new ChessAlgorithm();
		String[] simpleFieldBuild = CA.convertToSimple(getFieldBuild());
		int[][] AllWhiteMoves = CA.getWhitePossibleMoves(simpleFieldBuild);
		
		boolean hasOptions = false;
		
		for(int i = 0; i < AllWhiteMoves.length; i ++) {
			if(!CA.WhiteKingIsCheck(CA.Move(AllWhiteMoves[i][0], (AllWhiteMoves[i][1]), AllWhiteMoves[i][2], (AllWhiteMoves[i][3]), simpleFieldBuild))) {
				hasOptions = true;
			}
		}
		
		if(!hasOptions) {
			GameEnd = true;
			
			if(WhiteKingIsCheck()) {
				Winner = "Black Won";
			} else {
				Winner = "Remis";
			}
		}
		
	}
	
	private static boolean WhiteKingIsCheck() {
		
		char[][] Game2D = new char[8][8];
		
		for(int y = 0; y < 8; y ++) {
			for(int x = 0; x < 8; x ++) {
				Game2D[x][7-y] = PieceNameConv(x+1, y+1);
			}
		}
		
		if (canBlackPawnCaptureWhiteKing(Game2D) || canBlackRookCaptureWhiteKing(Game2D) || canWhiteKingBeCapturedByBlackKing(Game2D) || canBlackKnightCaptureWhiteKing(Game2D) || canBlackBishopCaptureWhiteKing(Game2D) || canBlackQueenCaptureWhiteKing(Game2D)) {
		    return true;
		}
		
		return false;
	}

	public static void DevelopWindow(JFrame frame, int x, int y) {
        
		AllowNextMove = false;
		
        JPanel BgPanel = new JPanel();
        BgPanel.setLayout(null);
        BgPanel.setBounds(x-4, 1, 150, 150);
        BgPanel.setBorder(BorderFactory.createRaisedBevelBorder());
        BgPanel.setBackground(new Color(120,80,30));
        
        if(BgPanel.getX()==526) {
			BgPanel.setLocation(451, BgPanel.getY());
			BgPanel.setForeground(Color.blue);
		}
        
        LayeredPane.add(BgPanel, Integer.valueOf(10));
        
        JButton InvokeQueen = new JButton(WhiteQueenModel);
        InvokeQueen.setBounds(3, 3, 70, 70);
        InvokeQueen.setFocusable(false);
        InvokeQueen.setBackground(new Color(140,100,50));
        InvokeQueen.setBorder(BorderFactory.createRaisedBevelBorder());
        
        JButton InvokeTower = new JButton(WhiteTowerModel);
        InvokeTower.setBounds(InvokeQueen.getX() + InvokeQueen.getWidth() + 3, 3, 70, 70);
        InvokeTower.setFocusable(false);
        InvokeTower.setBackground(new Color(140,100,50));
        InvokeTower.setBorder(BorderFactory.createRaisedBevelBorder());
        
        JButton InvokeRunner = new JButton(WhiteRunnerModel);
        InvokeRunner.setBounds(3, InvokeQueen.getY() + InvokeQueen.getHeight() + 3, 70, 70);
        InvokeRunner.setFocusable(false);
        InvokeRunner.setBackground(new Color(140,100,50));
        InvokeRunner.setBorder(BorderFactory.createRaisedBevelBorder());
        
        JButton InvokeHorse = new JButton(WhiteHorseModel);
        InvokeHorse.setBounds(InvokeQueen.getX() + InvokeQueen.getWidth() + 3, InvokeRunner.getY(), 70, 70);
        InvokeHorse.setFocusable(false);
        InvokeHorse.setBackground(new Color(140,100,50));
        InvokeHorse.setBorder(BorderFactory.createRaisedBevelBorder());
        
        ActionListener Restock = new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				
				if(e.getSource() == InvokeQueen) {
					
					if(WhiteFarmer1.getX()==x&&WhiteFarmer1.getY()==y) {
						setField(WhiteFarmer1, 9, 9);
						WhiteFarmer1.setVisible(false);
					}
					
					if(WhiteFarmer2.getX()==x&&WhiteFarmer2.getY()==y) {
						setField(WhiteFarmer2, 9, 9); 
						WhiteFarmer2.setVisible(false);
					}

					if(WhiteFarmer3.getX()==x&&WhiteFarmer3.getY()==y) {
						setField(WhiteFarmer3, 9, 9); 
						WhiteFarmer3.setVisible(false);
					}

					if(WhiteFarmer4.getX()==x&&WhiteFarmer4.getY()==y) {
						setField(WhiteFarmer4, 9, 9); 
						WhiteFarmer4.setVisible(false);
					}

					if(WhiteFarmer5.getX()==x&&WhiteFarmer5.getY()==y) {
						setField(WhiteFarmer5, 9, 9); 
						WhiteFarmer5.setVisible(false);
					}

					if(WhiteFarmer6.getX()==x&&WhiteFarmer6.getY()==y) {
						setField(WhiteFarmer6, 9, 9); 
						WhiteFarmer6.setVisible(false);
					}

					if(WhiteFarmer7.getX()==x&&WhiteFarmer7.getY()==y) {
						setField(WhiteFarmer7, 9, 9); 
						WhiteFarmer7.setVisible(false);
					}

					if(WhiteFarmer8.getX()==x&&WhiteFarmer8.getY()==y) {
						setField(WhiteFarmer8, 9, 9); 
						WhiteFarmer8.setVisible(false);
					}

					WhiteQueen.setLocation(x, y);
					WhiteQueen.setVisible(true);
				}
				
				if(e.getSource() == InvokeTower) {
					
					if(WhiteFarmer1.getX()==x&&WhiteFarmer1.getY()==y) {
						setField(WhiteFarmer1, 9, 9);
						WhiteFarmer1.setVisible(false);
					}
					
					if(WhiteFarmer2.getX()==x&&WhiteFarmer2.getY()==y) {
						setField(WhiteFarmer2, 9, 9); 
						WhiteFarmer2.setVisible(false);
					}

					if(WhiteFarmer3.getX()==x&&WhiteFarmer3.getY()==y) {
						setField(WhiteFarmer3, 9, 9); 
						WhiteFarmer3.setVisible(false);
					}

					if(WhiteFarmer4.getX()==x&&WhiteFarmer4.getY()==y) {
						setField(WhiteFarmer4, 9, 9); 
						WhiteFarmer4.setVisible(false);
					}

					if(WhiteFarmer5.getX()==x&&WhiteFarmer5.getY()==y) {
						setField(WhiteFarmer5, 9, 9); 
						WhiteFarmer5.setVisible(false);
					}

					if(WhiteFarmer6.getX()==x&&WhiteFarmer6.getY()==y) {
						setField(WhiteFarmer6, 9, 9); 
						WhiteFarmer6.setVisible(false);
					}

					if(WhiteFarmer7.getX()==x&&WhiteFarmer7.getY()==y) {
						setField(WhiteFarmer7, 9, 9); 
						WhiteFarmer7.setVisible(false);
					}

					if(WhiteFarmer8.getX()==x&&WhiteFarmer8.getY()==y) {
						setField(WhiteFarmer8, 9, 9); 
						WhiteFarmer8.setVisible(false);
					}
					
					if(!WhiteTower1.isVisible()) {
						WhiteTower1.setLocation(x, y);
						WhiteTower1.setVisible(true);
					} else {
						WhiteTower2.setLocation(x, y);
						WhiteTower2.setVisible(true);
					}
				}
				
				if(e.getSource() == InvokeHorse) {
					
					if(WhiteFarmer1.getX()==x&&WhiteFarmer1.getY()==y) {
						setField(WhiteFarmer1, 9, 9);
						WhiteFarmer1.setVisible(false);
					}
					
					if(WhiteFarmer2.getX()==x&&WhiteFarmer2.getY()==y) {
						setField(WhiteFarmer2, 9, 9); 
						WhiteFarmer2.setVisible(false);
					}

					if(WhiteFarmer3.getX()==x&&WhiteFarmer3.getY()==y) {
						setField(WhiteFarmer3, 9, 9); 
						WhiteFarmer3.setVisible(false);
					}

					if(WhiteFarmer4.getX()==x&&WhiteFarmer4.getY()==y) {
						setField(WhiteFarmer4, 9, 9); 
						WhiteFarmer4.setVisible(false);
					}

					if(WhiteFarmer5.getX()==x&&WhiteFarmer5.getY()==y) {
						setField(WhiteFarmer5, 9, 9); 
						WhiteFarmer5.setVisible(false);
					}

					if(WhiteFarmer6.getX()==x&&WhiteFarmer6.getY()==y) {
						setField(WhiteFarmer6, 9, 9); 
						WhiteFarmer6.setVisible(false);
					}

					if(WhiteFarmer7.getX()==x&&WhiteFarmer7.getY()==y) {
						setField(WhiteFarmer7, 9, 9); 
						WhiteFarmer7.setVisible(false);
					}

					if(WhiteFarmer8.getX()==x&&WhiteFarmer8.getY()==y) {
						setField(WhiteFarmer8, 9, 9); 
						WhiteFarmer8.setVisible(false);
					}
					
					if(!WhiteHorse1.isVisible()) {
						WhiteHorse1.setLocation(x, y);
						WhiteHorse1.setVisible(true);
					} else {
						WhiteHorse2.setLocation(x, y);
						WhiteHorse2.setVisible(true);
					}
					
				}
				
				if(e.getSource() == InvokeRunner) {
					
					if(WhiteFarmer1.getX()==x&&WhiteFarmer1.getY()==y) {
						setField(WhiteFarmer1, 9, 9);
						WhiteFarmer1.setVisible(false);
					}
					
					if(WhiteFarmer2.getX()==x&&WhiteFarmer2.getY()==y) {
						setField(WhiteFarmer2, 9, 9); 
						WhiteFarmer2.setVisible(false);
					}

					if(WhiteFarmer3.getX()==x&&WhiteFarmer3.getY()==y) {
						setField(WhiteFarmer3, 9, 9); 
						WhiteFarmer3.setVisible(false);
					}

					if(WhiteFarmer4.getX()==x&&WhiteFarmer4.getY()==y) {
						setField(WhiteFarmer4, 9, 9); 
						WhiteFarmer4.setVisible(false);
					}

					if(WhiteFarmer5.getX()==x&&WhiteFarmer5.getY()==y) {
						setField(WhiteFarmer5, 9, 9); 
						WhiteFarmer5.setVisible(false);
					}

					if(WhiteFarmer6.getX()==x&&WhiteFarmer6.getY()==y) {
						setField(WhiteFarmer6, 9, 9); 
						WhiteFarmer6.setVisible(false);
					}

					if(WhiteFarmer7.getX()==x&&WhiteFarmer7.getY()==y) {
						setField(WhiteFarmer7, 9, 9); 
						WhiteFarmer7.setVisible(false);
					}

					if(WhiteFarmer8.getX()==x&&WhiteFarmer8.getY()==y) {
						setField(WhiteFarmer8, 9, 9); 
						WhiteFarmer8.setVisible(false);
					}
					
					if(!WhiteRunner1.isVisible()) {
						WhiteRunner1.setLocation(x, y);
						WhiteRunner1.setVisible(true);
					} else {
						WhiteRunner2.setLocation(x, y);
						WhiteRunner2.setVisible(true);
					}
					
				}
				
				AllowNextMove = true;
				LayeredPane.remove(BgPanel);
				try {
					playPromote();
				} catch (UnsupportedAudioFileException | IOException | LineUnavailableException e1) {
					e1.printStackTrace();
				}
				
				DefaultColors();
			}
        	
        };
        
        InvokeQueen.addActionListener(Restock);
        InvokeTower.addActionListener(Restock);
        InvokeRunner.addActionListener(Restock);
        InvokeHorse.addActionListener(Restock);
        
        if(WhiteQueen.isVisible()) {
        	InvokeQueen.setEnabled(false);
        } else {
        	InvokeQueen.setEnabled(true);
        }
        
        if(WhiteTower1.isVisible()&&WhiteTower2.isVisible()) {
        	InvokeTower.setEnabled(false);
        } else {
        	InvokeTower.setEnabled(true);
        }
        
        if(WhiteHorse1.isVisible()&&WhiteHorse2.isVisible()) {
        	InvokeHorse.setEnabled(false);
        } else {
        	InvokeHorse.setEnabled(true);
        }
        
        if(WhiteRunner1.isVisible()&&WhiteRunner2.isVisible()) {
        	InvokeRunner.setEnabled(false);
        } else {
        	InvokeRunner.setEnabled(true);
        }
        
        BgPanel.add(InvokeQueen);
        BgPanel.add(InvokeTower);
        BgPanel.add(InvokeRunner);
        BgPanel.add(InvokeHorse);
        
        BgPanel.addMouseListener(new MouseListener() {

			@Override
			public void mouseClicked(MouseEvent e) {
				
			}

			@Override
			public void mousePressed(MouseEvent e) {
				
			}

			@Override
			public void mouseReleased(MouseEvent e) {
				
			}

			@Override
			public void mouseEntered(MouseEvent e) {
				
				InvokeQueen.setVisible(true);
				
		        if(WhiteQueen.isVisible()) {
		        	InvokeQueen.setEnabled(false);
		        } else {
		        	InvokeQueen.setEnabled(true);
		        }
		        
		        if(WhiteTower1.isVisible()&&WhiteTower2.isVisible()) {
		        	InvokeTower.setEnabled(false);
		        } else {
		        	InvokeTower.setEnabled(true);
		        }
		        
		        if(WhiteHorse1.isVisible()&&WhiteHorse2.isVisible()) {
		        	InvokeHorse.setEnabled(false);
		        } else {
		        	InvokeHorse.setEnabled(true);
		        }
		        
		        if(WhiteRunner1.isVisible()&&WhiteRunner2.isVisible()) {
		        	InvokeRunner.setEnabled(false);
		        } else {
		        	InvokeRunner.setEnabled(true);
		        }
				
				if(BgPanel.getX()==526) {
					BgPanel.setLocation(451, BgPanel.getY());
					BgPanel.setForeground(Color.blue);
				}
				
				BgPanel.setSize(150, 150);
			}

			@Override
			public void mouseExited(MouseEvent e) {
				if (BgPanel.contains(e.getPoint())) {
					return;
				}
				InvokeQueen.setVisible(false);
				if(BgPanel.getForeground()==Color.blue) {
					BgPanel.setLocation(526, BgPanel.getY());
				}
				BgPanel.setSize(15, 15);
				
				if(!InvokeRunner.isEnabled()&&!InvokeHorse.isEnabled()&&!InvokeTower.isEnabled()&&!InvokeQueen.isEnabled()) {
					AllowNextMove = true;
				}
			}
        	
        });
	}
	
	public static String ChessAlLastMove() {
		
	    String newFieldBuild = getFieldBuild();
	    
	    String MovedFigure = findMovedPart(OldFieldBuild, newFieldBuild);
	    
		String[] oB = OldFieldBuild.split(";");
		String[] nB = newFieldBuild.split(";");
		
		int oldField[] = {0, 0};
		int newField[] = {0, 0};
		
		for(int i = 0; i < oB.length; i ++) {
			if(!oB[i].equals(nB[i])) {
				
				if(oB[i].equals(MovedFigure)) {
					oldField[1] = i / 8 + 1;
					oldField[0] = i % 8 + 1;
				}
				
				if(nB[i].equals(MovedFigure)) {
					newField[1] = i / 8 + 1;
					newField[0] = i % 8 + 1;
				}
			}
		}
		
		//System.out.println(MovedFigure + ": " + oldField[0] + ", " + oldField[1] + " -> " + newField[0] + ", " + newField[1]); TODO
		
		return MovedFigure;
	}
	
	public static int[][] ChessAlMoves() {
		
		String newFieldBuild = getFieldBuild();
	    
	    String MovedFigure = findMovedPart(OldFieldBuild, newFieldBuild);
	    
		String[] oB = OldFieldBuild.split(";");
		String[] nB = newFieldBuild.split(";");
		
		int Fields[][] = {{0, 0}, {0, 0}};
		
		for(int i = 0; i < oB.length; i ++) {
			if(!oB[i].equals(nB[i])) {
				
				if(oB[i].equals(MovedFigure)) {
					Fields[0][0] = i / 8 + 1;
					Fields[0][1] = i % 8 + 1;
				}
				
				if(nB[i].equals(MovedFigure)) {
					Fields[1][0] = i / 8 + 1;
					Fields[1][1] = i % 8 + 1;
				}
			}
		}
		
		return Fields;
	}
	
    public static String findMovedPart(String oldFieldBuild, String newFieldBuild) {
        String[] oldParts = oldFieldBuild.split(";");
        String[] newParts = newFieldBuild.split(";");

        int minLen = Math.min(oldParts.length, newParts.length);
        for (int i = 0; i < minLen; i++) {
            if (!oldParts[i].equals(newParts[i]) && !newParts[i].equals("/")) {
                return newParts[i];
            }
        }

        if (oldParts.length < newParts.length) {
            return newParts[minLen];
        } else if (oldParts.length > newParts.length) {
            return oldParts[minLen];
        } else {
            return "";
        }
    }
	
	public static String getFieldBuild() {
		String FieldBuild = "";
		
		for(int y = 1; y < 9; y ++) {
			for(int x = 1; x < 9; x ++) {

				FieldBuild = FieldBuild + ";" + getPieceNameAt(x, y);
				
			}
		}
		
		FieldBuild = FieldBuild.substring(1);
		
		return FieldBuild;
	}
	
	public static void setChessAl(ChessAlgorithm ChessAl) {

		String OldFieldBuild = getFieldBuild();
		String NewFieldBuild = getStringData(ChessAl.setAi(OldFieldBuild, ChessBotStrenght));
		
    	if(!GameEnd) {
    		
    		char[][] Game2D = new char[8][8];
			
			for(int y = 0; y < 8; y ++) {
				for(int x = 0; x < 8; x ++) {
					Game2D[x][7-y] = PieceNameConv(x+1, y+1);
				}
			}
    		
			String FigureSet = "/";
			String FigureKilled = "/";
			int FigureNewField = -1;
			
	        String[] array1 = OldFieldBuild.split(";");
	        String[] array2 = NewFieldBuild.split(";");
	        
	        for(int i = 0; i < array1.length; i ++) {
	        	
	        	if(!array2[i].equals(array1[i])) {
	        		if(!array2[i].equals("/")) {
	        			FigureKilled = array1[i];
	            		FigureSet = array2[i];
	        		} else {
	            		FigureSet = array1[i];
	        		}
	        		
	        		if(!array1[i].equals(FigureSet)) {
	        			FigureNewField = i+1;
	        		}
	        	}
	        	
	        }
	        
	        if(!FigureKilled.equals("/")) {
	        	
	        	int X = 0;
	        	int Y = ((FigureNewField - 1) / 8) + 1;
	        	int FieldCopy = ((FigureNewField - 1) % 8) + 1;
	        	
	        	for(int i = 1; i < FieldCopy; i ++) {
	    			if(i==1) {
	    			X = X + 80;
	    			} else {
	    				X = X + 75;
	    			}
	    		}
	    		
	    		if(X == 0) {
	    			X = X + 5;
	    		}
	        	
	        	Y = (8-Y)*75;
		        
	        	killFiguresOnFieldForBlack(X, Y);
	        	
				if (canBlackPawnCaptureWhiteKing(Game2D) || canBlackRookCaptureWhiteKing(Game2D) || canWhiteKingBeCapturedByBlackKing(Game2D) || canBlackKnightCaptureWhiteKing(Game2D) || canBlackBishopCaptureWhiteKing(Game2D) || canBlackQueenCaptureWhiteKing(Game2D)) {
					try {
						playCheckmate();
					} catch (UnsupportedAudioFileException | IOException
							| LineUnavailableException e1) {
						e1.printStackTrace();
					}
					
				} else {
					
					try {
						playFigureKilled();
					} catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
						e.printStackTrace();
					}
				
				}
				
	        } else {
	        	
	        	if (canBlackPawnCaptureWhiteKing(Game2D) || canBlackRookCaptureWhiteKing(Game2D) || canWhiteKingBeCapturedByBlackKing(Game2D) || canBlackKnightCaptureWhiteKing(Game2D) || canBlackBishopCaptureWhiteKing(Game2D) || canBlackQueenCaptureWhiteKing(Game2D)) {
					try {
						playCheckmate();
					} catch (UnsupportedAudioFileException | IOException
							| LineUnavailableException e1) {
						e1.printStackTrace();
					}
				} else {
	        	
		        	try {
						playFigureMoved();
					} catch (UnsupportedAudioFileException | IOException | LineUnavailableException e1) {
						e1.printStackTrace();
					}
	        	
				}
	        }
        	
        }
        
	}
	
	public static String getStringData(String[] NewField) {
		
		String StringData = "";
		
		for(int y = 0; y < 8; y ++) {
			
			for(int x = 0; x < 8; x ++) {
				StringData = StringData + NewField[x+y*8] + ";";
				
				switch(NewField[x+y*8]) {

					case "WT1":
						setField(WhiteTower1, x+1, y+1);
					break;
					
					case "WT2":
						setField(WhiteTower2, x+1, y+1);
					break;
					
					case "WR1":
						setField(WhiteRunner1, x+1, y+1);
					break;
					
					case "WR2":
						setField(WhiteRunner2, x+1, y+1);
					break;
					
					case "WH1":
						setField(WhiteHorse1, x+1, y+1);
					break;
					
					case "WH2":
						setField(WhiteHorse2, x+1, y+1);
					break;
					
					case "WQ":
						setField(WhiteQueen, x+1, y+1);
					break;
					
					case "WK":
						setField(WhiteKing, x+1, y+1);
					break;
					
					case "WF1":
						setField(WhiteFarmer1, x+1, y+1);
					break;
					
					case "WF2":
						setField(WhiteFarmer2, x+1, y+1);
					break;
					
					case "WF3":
						setField(WhiteFarmer3, x+1, y+1);
					break;
					
					case "WF4":
						setField(WhiteFarmer4, x+1, y+1);
					break;
					
					case "WF5":
						setField(WhiteFarmer5, x+1, y+1);
					break;
					
					case "WF6":
						setField(WhiteFarmer6, x+1, y+1);
					break;
					
					case "WF7":
						setField(WhiteFarmer7, x+1, y+1);
					break;
					
					case "WF8":
						setField(WhiteFarmer8, x+1, y+1);
					break;
					
					case "BT1":
						setField(BlackTower1, x+1, y+1);
					break;
					
					case "BT2":
						setField(BlackTower2, x+1, y+1);
					break;
					
					case "BR1":
						setField(BlackRunner1, x+1, y+1);
					break;
					
					case "BR2":
						setField(BlackRunner2, x+1, y+1);
					break;
					
					case "BH1":
						setField(BlackHorse1, x+1, y+1);
					break;
					
					case "BH2":
						setField(BlackHorse2, x+1, y+1);
					break;
					
					case "BQ":
						setField(BlackQueen, x+1, y+1);
					break;
					
					case "BK":
						setField(BlackKing, x+1, y+1);
					break;
					
					case "BF1":
						setField(BlackFarmer1, x+1, y+1);
					break;
					
					case "BF2":
						setField(BlackFarmer2, x+1, y+1);
					break;
					
					case "BF3":
						setField(BlackFarmer3, x+1, y+1);
					break;
					
					case "BF4":
						setField(BlackFarmer4, x+1, y+1);
					break;
					
					case "BF5":
						setField(BlackFarmer5, x+1, y+1);
					break;
					
					case "BF6":
						setField(BlackFarmer6, x+1, y+1);
					break;
					
					case "BF7":
						setField(BlackFarmer7, x+1, y+1);
					break;
					
					case "BF8":
						setField(BlackFarmer8, x+1, y+1);
					break;
					
					case "/":
						break;

					default:
						System.err.println(NewField[x+y*8]);
						break;
				
				}
				
			}
			
		}
		
		return StringData.substring(0, StringData.length()-1);
		
	}

	public static Object getPieceAt(int FieldX, int FieldY, boolean CalculateToFields) {
		
		if(CalculateToFields) {
			int FieldCopy = FieldX;
			FieldX = 0;
			
			for(int i = 1; i < FieldCopy; i ++) {
				if(i==1) {
				FieldX = FieldX + 80;
				} else {
					FieldX = FieldX + 75;
				}
			}
			
			if(FieldX == 0) {
				FieldX = FieldX + 5;
			}
			FieldY = (8-FieldY) * 75;
		}
		
		if(BlackFarmer1.getX()==FieldX&&BlackFarmer1.getY()==FieldY) {
			return BlackFarmer1;
		}
		
		if(BlackFarmer2.getX()==FieldX&&BlackFarmer2.getY()==FieldY) {
			return BlackFarmer2;
		}

		if(BlackFarmer3.getX()==FieldX&&BlackFarmer3.getY()==FieldY) {
			return BlackFarmer3;
		}

		if(BlackFarmer4.getX()==FieldX&&BlackFarmer4.getY()==FieldY) {
			return BlackFarmer4;
		}

		if(BlackFarmer5.getX()==FieldX&&BlackFarmer5.getY()==FieldY) {
			return BlackFarmer5;
		}

		if(BlackFarmer6.getX()==FieldX&&BlackFarmer6.getY()==FieldY) {
			return BlackFarmer6;
		}

		if(BlackFarmer7.getX()==FieldX&&BlackFarmer7.getY()==FieldY) {
			return BlackFarmer7;
		}

		if(BlackFarmer8.getX()==FieldX&&BlackFarmer8.getY()==FieldY) {
			return BlackFarmer8;
		}
		
		if(BlackTower1.getX()==FieldX&&BlackTower1.getY()==FieldY) {
			return BlackTower1;
		}
		
		if(BlackTower2.getX()==FieldX&&BlackTower2.getY()==FieldY) {
			return BlackTower2;
		}
		
		if(BlackRunner1.getX()==FieldX&&BlackRunner1.getY()==FieldY) {
			return BlackRunner1;
		}
		
		if(BlackRunner2.getX()==FieldX&&BlackRunner2.getY()==FieldY) {
			return BlackRunner2;
		}
		
		if(BlackHorse1.getX()==FieldX&&BlackHorse1.getY()==FieldY) {
			return BlackHorse1;
		}
		
		if(BlackHorse2.getX()==FieldX&&BlackHorse2.getY()==FieldY) {
			return BlackHorse2;
		}
		
		if(BlackQueen.getX()==FieldX&&BlackQueen.getY()==FieldY) {
			return BlackQueen;
		}
		
		if(BlackKing.getX()==FieldX&&BlackKing.getY()==FieldY) {
			return BlackKing;
		}
		
		if(WhiteFarmer1.getX()==FieldX&&WhiteFarmer1.getY()==FieldY) {
			return WhiteFarmer1;
		}
		
		if(WhiteFarmer2.getX()==FieldX&&WhiteFarmer2.getY()==FieldY) {
			return WhiteFarmer2;
		}

		if(WhiteFarmer3.getX()==FieldX&&WhiteFarmer3.getY()==FieldY) {
			return WhiteFarmer3;
		}

		if(WhiteFarmer4.getX()==FieldX&&WhiteFarmer4.getY()==FieldY) {
			return WhiteFarmer4;
		}

		if(WhiteFarmer5.getX()==FieldX&&WhiteFarmer5.getY()==FieldY) {
			return WhiteFarmer5;
		}

		if(WhiteFarmer6.getX()==FieldX&&WhiteFarmer6.getY()==FieldY) {
			return WhiteFarmer6;
		}

		if(WhiteFarmer7.getX()==FieldX&&WhiteFarmer7.getY()==FieldY) {
			return WhiteFarmer7;
		}

		if(WhiteFarmer8.getX()==FieldX&&WhiteFarmer8.getY()==FieldY) {
			return WhiteFarmer8;
		}
		
		if(WhiteTower1.getX()==FieldX&&WhiteTower1.getY()==FieldY) {
			return WhiteTower1;
		}
		
		if(WhiteTower2.getX()==FieldX&&WhiteTower2.getY()==FieldY) {
			return WhiteTower2;
		}
		
		if(WhiteRunner1.getX()==FieldX&&WhiteRunner1.getY()==FieldY) {
			return WhiteRunner1;
		}
		
		if(WhiteRunner2.getX()==FieldX&&WhiteRunner2.getY()==FieldY) {
			return WhiteRunner2;
		}
		
		if(WhiteHorse1.getX()==FieldX&&WhiteHorse1.getY()==FieldY) {
			return WhiteHorse1;
		}
		
		if(WhiteHorse2.getX()==FieldX&&WhiteHorse2.getY()==FieldY) {
			return WhiteHorse2;
		}
		
		if(WhiteQueen.getX()==FieldX&&WhiteQueen.getY()==FieldY) {
			return WhiteQueen;
		}
		
		if(WhiteKing.getX()==FieldX&&WhiteKing.getY()==FieldY) {
			return WhiteKing;
		}
		
		return null;
	}
	
	public static boolean checkObjMove(JLabel obj, int currentX, int currentY, int futureX, int futureY) {
		
	    int[] oldField = getField(obj, currentX, currentY, true);
	    int oldFieldX = oldField[0];
	    int oldFieldY = oldField[1];

	    int[] newField = getField(obj, futureX, futureY, true);
	    int newFieldX = newField[0];
	    int newFieldY = newField[1];

	    int deltaX = Math.abs(oldFieldX - newFieldX);
	    int deltaY = Math.abs(oldFieldY - newFieldY);

	    if (obj == WhiteTower1 || obj == WhiteTower2) {
	    	if(oldFieldX==newFieldX&&oldFieldY==newFieldY) {
	    		return false;
	    	} else {
		        if (oldFieldX == newFieldX || oldFieldY == newFieldY) {
		            int startX, startY, endX, endY;
	
		            if (oldFieldX == newFieldX) {
		                startY = oldFieldY < newFieldY ? oldFieldY + 1 : newFieldY + 1;
		                endY = oldFieldY < newFieldY ? newFieldY : oldFieldY;
		                startX = oldFieldX;
		                endX = oldFieldX;
		            } else {
		                startX = oldFieldX < newFieldX ? oldFieldX + 1 : newFieldX + 1;
		                endX = oldFieldX < newFieldX ? newFieldX : oldFieldX;
		                startY = oldFieldY;
		                endY = oldFieldY;
		            }
	
		            while (startY < endY || startX < endX) {
		                if (getPieceAt(startX, startY, true) != null) {
		                    return false;
		                }
	
		                if (oldFieldX == newFieldX) {
		                    startY++;
		                } else {
		                    startX++;
		                }
		            }
	
		            return true;
		        }
	    	}
	    }

	    if (obj == WhiteHorse1 || obj == WhiteHorse2) {
	    	if(oldFieldX==newFieldX&&oldFieldY==newFieldY) {
	    		return false;
	    	} else {
		        if ((deltaX == 1 && deltaY == 2) || (deltaX == 2 && deltaY == 1)) {
		            return true;
		        }
	    	}
	    }

	    if (obj == WhiteRunner1 || obj == WhiteRunner2) {
	    	if(oldFieldX==newFieldX&&oldFieldY==newFieldY) {
	    		return false;
	    	} else {
		        if (deltaX == deltaY) {
		            int startX = oldFieldX < newFieldX ? oldFieldX + 1 : oldFieldX - 1;
		            int startY = oldFieldY < newFieldY ? oldFieldY + 1 : oldFieldY - 1;
		            int endX = newFieldX;
		            int endY = newFieldY;
	
		            while (startX != endX && startY != endY) {
		                if (getPieceAt(startX, startY, true) != null) {
		                    return false;
		                }
	
		                startX = startX < endX ? startX + 1 : startX - 1;
		                startY = startY < endY ? startY + 1 : startY - 1;
		            }
	
		            return true;
		        }
	    	}
	    }

	    if (obj == WhiteFarmer1 || obj == WhiteFarmer2 || obj == WhiteFarmer3 || obj == WhiteFarmer4 ||
	            obj == WhiteFarmer5 || obj == WhiteFarmer6 || obj == WhiteFarmer7 || obj == WhiteFarmer8) {
	    	if(oldFieldX==newFieldX&&oldFieldY==newFieldY) {
	    		return false;
	    	} else {
		        if (oldFieldY == 2 && oldFieldY == newFieldY - 2 && oldFieldX == newFieldX) { //Start Zug 
		            if (!CheckIfEnemyFigureOnCoord(currentX, currentY - 150, false) && !checkIfFigureOnPath(currentX, currentY - 150, futureX, futureY)) {
		                return true;
		            }
		        }
	
		        if (oldFieldY == newFieldY - 1 && oldFieldX == newFieldX) { //Standard zug 
		            if (!CheckIfEnemyFigureOnCoord(currentX, currentY - 75, false) && !checkIfFigureOnPath(currentX, currentY - 75, futureX, futureY)) {
		                return true;
		            }
		        }
	
		        if ((oldFieldY == newFieldY - 1 && oldFieldX == newFieldX + 1) || (oldFieldY == newFieldY - 1 && oldFieldX == newFieldX - 1)) { //Schlag zug
		            if (CheckIfEnemyFigureOnCoord(futureX, futureY, false)) {
		                return true;
		            }
		        }
	    	}
	    }

	    if (obj == WhiteQueen) {
	    	
	    	if(oldFieldX==newFieldX&&oldFieldY==newFieldY) {
	    		return false;
	    	} else {
	    		
		        if (oldFieldX == newFieldX || oldFieldY == newFieldY) {
		            int startX, startY, endX, endY;
	
		            if (oldFieldX == newFieldX) {
		                startY = oldFieldY < newFieldY ? oldFieldY + 1 : newFieldY + 1;
		                endY = oldFieldY < newFieldY ? newFieldY : oldFieldY;
		                startX = oldFieldX;
		                endX = oldFieldX;
		            } else {
		                startX = oldFieldX < newFieldX ? oldFieldX + 1 : newFieldX + 1;
		                endX = oldFieldX < newFieldX ? newFieldX : oldFieldX;
		                startY = oldFieldY;
		                endY = oldFieldY;
		            }
		            
		            while (startY < endY || startX < endX) {
		                if (getPieceAt(startX, startY, true) != null) {
		                    return false;
		                }
	
		                if (oldFieldX == newFieldX) {
		                    startY++;
		                } else {
		                    startX++;
		                }
		            }
	
		            return true;
		        }
		        
		        if (deltaX == deltaY) {
		            int startX = oldFieldX < newFieldX ? oldFieldX + 1 : oldFieldX - 1;
		            int startY = oldFieldY < newFieldY ? oldFieldY + 1 : oldFieldY - 1;
		            int endX = newFieldX;
		            int endY = newFieldY;
	
		            while (startX != endX && startY != endY) {
		                if (getPieceAt(startX, startY, true) != null) {
		                    return false;
		                }
	
		                startX = startX < endX ? startX + 1 : startX - 1;
		                startY = startY < endY ? startY + 1 : startY - 1;
		            }
	
		            return true;
		        }
	    	}
	    }

	    if (obj == WhiteKing) {
	    	if(oldFieldX==newFieldX&&oldFieldY==newFieldY) {
	    		return false;
	    	} else {
		        if ((Math.abs(oldFieldX - newFieldX) <= 1) && (Math.abs(oldFieldY - newFieldY) <= 1)) {
		            return true;
		        }
	    	}
	    }

	    return false;
	}

	public static boolean checkIfFigureOnPath(int startX, int startY, int endX, int endY) {
	    int stepX = Integer.compare(endX, startX);
	    int stepY = Integer.compare(endY, startY);

	    int currentX = startX + stepX;
	    int currentY = startY + stepY;

	    while (currentX != endX || currentY != endY) {
	        if (getPieceAt(currentX, currentY, true) != null) {
	            return true;
	        }

	        currentX += stepX;
	        currentY += stepY;
	    }

	    return false;
	}

	public static String getPieceNameAt(int FieldX, int FieldY) {
		
		int FieldCopy = FieldX;
		FieldX = 0;
		
		for(int i = 1; i < FieldCopy; i ++) {
			if(i==1) {
			FieldX = FieldX + 80;
			} else {
				FieldX = FieldX + 75;
			}
		}
		
		if(FieldX == 0) {
			FieldX = FieldX + 5;
		}
		FieldY = (8-FieldY) * 75;
		
		if(BlackFarmer1.getX()==FieldX&&BlackFarmer1.getY()==FieldY) {
			return "BF1";
		}
		
		if(BlackFarmer2.getX()==FieldX&&BlackFarmer2.getY()==FieldY) {
			return "BF2";
		}

		if(BlackFarmer3.getX()==FieldX&&BlackFarmer3.getY()==FieldY) {
			return "BF3";
		}

		if(BlackFarmer4.getX()==FieldX&&BlackFarmer4.getY()==FieldY) {
			return "BF4";
		}

		if(BlackFarmer5.getX()==FieldX&&BlackFarmer5.getY()==FieldY) {
			return "BF5";
		}

		if(BlackFarmer6.getX()==FieldX&&BlackFarmer6.getY()==FieldY) {
			return "BF6";
		}

		if(BlackFarmer7.getX()==FieldX&&BlackFarmer7.getY()==FieldY) {
			return "BF7";
		}

		if(BlackFarmer8.getX()==FieldX&&BlackFarmer8.getY()==FieldY) {
			return "BF8";
		}
		
		if(BlackTower1.getX()==FieldX&&BlackTower1.getY()==FieldY) {
			return "BT1";
		}
		
		if(BlackTower2.getX()==FieldX&&BlackTower2.getY()==FieldY) {
			return "BT2";
		}
		
		if(BlackRunner1.getX()==FieldX&&BlackRunner1.getY()==FieldY) {
			return "BR1";
		}
		
		if(BlackRunner2.getX()==FieldX&&BlackRunner2.getY()==FieldY) {
			return "BR2";
		}
		
		if(BlackHorse1.getX()==FieldX&&BlackHorse1.getY()==FieldY) {
			return "BH1";
		}
		
		if(BlackHorse2.getX()==FieldX&&BlackHorse2.getY()==FieldY) {
			return "BH2";
		}
		
		if(BlackQueen.getX()==FieldX&&BlackQueen.getY()==FieldY) {
			return "BQ";
		}
		
		if(BlackKing.getX()==FieldX&&BlackKing.getY()==FieldY) {
			return "BK";
		}
		
		if(WhiteFarmer1.getX()==FieldX&&WhiteFarmer1.getY()==FieldY) {
			return "WF1";
		}
		
		if(WhiteFarmer2.getX()==FieldX&&WhiteFarmer2.getY()==FieldY) {
			return "WF2";
		}

		if(WhiteFarmer3.getX()==FieldX&&WhiteFarmer3.getY()==FieldY) {
			return "WF3";
		}

		if(WhiteFarmer4.getX()==FieldX&&WhiteFarmer4.getY()==FieldY) {
			return "WF4";
		}

		if(WhiteFarmer5.getX()==FieldX&&WhiteFarmer5.getY()==FieldY) {
			return "WF5";
		}

		if(WhiteFarmer6.getX()==FieldX&&WhiteFarmer6.getY()==FieldY) {
			return "WF6";
		}

		if(WhiteFarmer7.getX()==FieldX&&WhiteFarmer7.getY()==FieldY) {
			return "WF7";
		}

		if(WhiteFarmer8.getX()==FieldX&&WhiteFarmer8.getY()==FieldY) {
			return "WF8";
		}
		
		if(WhiteTower1.getX()==FieldX&&WhiteTower1.getY()==FieldY) {
			return "WT1";
		}
		
		if(WhiteTower2.getX()==FieldX&&WhiteTower2.getY()==FieldY) {
			return "WT2";
		}
		
		if(WhiteRunner1.getX()==FieldX&&WhiteRunner1.getY()==FieldY) {
			return "WR1";
		}
		
		if(WhiteRunner2.getX()==FieldX&&WhiteRunner2.getY()==FieldY) {
			return "WR2";
		}
		
		if(WhiteHorse1.getX()==FieldX&&WhiteHorse1.getY()==FieldY) {
			return "WH1";
		}
		
		if(WhiteHorse2.getX()==FieldX&&WhiteHorse2.getY()==FieldY) {
			return "WH2";
		}
		
		if(WhiteQueen.getX()==FieldX&&WhiteQueen.getY()==FieldY) {
			return "WQ";
		}
		
		if(WhiteKing.getX()==FieldX&&WhiteKing.getY()==FieldY) {
			return "WK";
		}
		
		return "/";
	}

	public static String getObj(JLabel Obj) {
		
		if(Obj==WhiteFarmer1||Obj==WhiteFarmer2||Obj==WhiteFarmer3||Obj==WhiteFarmer4||Obj==WhiteFarmer5||Obj==WhiteFarmer6||Obj==WhiteFarmer7||Obj==WhiteFarmer8) {
			return "";
		}
		
		if(Obj==WhiteTower1||Obj==WhiteTower2) {
			return "R;";
		}
		
		if(Obj==WhiteHorse1||Obj==WhiteHorse2) {
			return "K;";
		}

		if(Obj==WhiteRunner1||Obj==WhiteRunner2) {
			return "B;";
		}

		if(Obj==WhiteQueen) {
			return "Q;";
		}

		if(Obj==WhiteKing) {
			return "K;";
		}
		
		return "?;";
		
	}
	
	public static boolean CheckIfLegalMove(JLabel Obj, int X, int Y) {
		
		if(getPieceAt(X, Y, false)==null) {
			try {
				playFigureMoved();
			} catch (UnsupportedAudioFileException | IOException | LineUnavailableException e1) {
				e1.printStackTrace();
			}
			return true;
		}
		
		if(getPieceAt(X, Y, false)==WhiteFarmer1||getPieceAt(X, Y, false)==WhiteFarmer2||getPieceAt(X, Y, false)==WhiteFarmer3||getPieceAt(X, Y, false)==WhiteFarmer4||getPieceAt(X, Y, false)==WhiteFarmer5||getPieceAt(X, Y, false)==WhiteFarmer6||getPieceAt(X, Y, false)==WhiteFarmer7||getPieceAt(X, Y, false)==WhiteFarmer8) {
			return false;
		}
		
		if(getPieceAt(X, Y, false)==WhiteTower1||getPieceAt(X, Y, false)==WhiteTower2) {
			return false;
		}
		
		if(getPieceAt(X, Y, false)==WhiteRunner1||getPieceAt(X, Y, false)==WhiteRunner2) {
			return false;
		}
		
		if(getPieceAt(X, Y, false)==WhiteHorse1||getPieceAt(X, Y, false)==WhiteHorse2) {
			return false;
		}
		
		if(getPieceAt(X, Y, false)==WhiteQueen||getPieceAt(X, Y, false)==WhiteKing) {
			return false;
		}
		
		if(getPieceAt(X, Y, false)==BlackFarmer1||getPieceAt(X, Y, false)==BlackFarmer2||getPieceAt(X, Y, false)==BlackFarmer3||getPieceAt(X, Y, false)==BlackFarmer4||getPieceAt(X, Y, false)==BlackFarmer5||getPieceAt(X, Y, false)==BlackFarmer6||getPieceAt(X, Y, false)==BlackFarmer7||getPieceAt(X, Y, false)==BlackFarmer8) {
			killFiguresOnField(X, Y);
			try {
				playFigureKilled();
			} catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
				e.printStackTrace();
			}
			return true;
		}
		
		if(getPieceAt(X, Y, false)==BlackTower1||getPieceAt(X, Y, false)==BlackTower2) {
			killFiguresOnField(X, Y);
			try {
				playFigureKilled();
			} catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
				e.printStackTrace();
			}
			return true;
		}
		
		if(getPieceAt(X, Y, false)==BlackRunner1||getPieceAt(X, Y, false)==BlackRunner2) {
			killFiguresOnField(X, Y);
			try {
				playFigureKilled();
			} catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
				e.printStackTrace();
			}
			return true;
		}
		
		if(getPieceAt(X, Y, false)==BlackHorse1||getPieceAt(X, Y, false)==BlackHorse2) {
			killFiguresOnField(X, Y);
			try {
				playFigureKilled();
			} catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
				e.printStackTrace();
			}
			return true;
		}
		
		if(getPieceAt(X, Y, false)==BlackQueen||getPieceAt(X, Y, false)==BlackKing) {
			killFiguresOnField(X, Y);
			try {
				playFigureKilled();
			} catch (UnsupportedAudioFileException | IOException | LineUnavailableException e) {
				e.printStackTrace();
			}
			return true;
		}

		System.err.println("Unknown Move!");
		return false;
	}
	
	public static boolean CheckIfEnemyFigureOnCoord(int FieldX, int FieldY, boolean toFields) {
		
		if(toFields) {
			
			int FieldCopy = FieldX;
			FieldX = 0;
			
			for(int i = 1; i < FieldCopy; i ++) {
				if(i==1) {
				FieldX = FieldX + 80;
				} else {
					FieldX = FieldX + 75;
				}
			}
			
			if(FieldX == 0) {
				FieldX = FieldX + 5;
			}
			FieldY = (8-FieldY) * 75;
			
		}
		
		if(BlackFarmer1.getX()==FieldX&&BlackFarmer1.getY()==FieldY) {
			return true;
		}
		
		if(BlackFarmer2.getX()==FieldX&&BlackFarmer2.getY()==FieldY) {
			return true;
		}

		if(BlackFarmer3.getX()==FieldX&&BlackFarmer3.getY()==FieldY) {
			return true;
		}

		if(BlackFarmer4.getX()==FieldX&&BlackFarmer4.getY()==FieldY) {
			return true;
		}

		if(BlackFarmer5.getX()==FieldX&&BlackFarmer5.getY()==FieldY) {
			return true;
		}

		if(BlackFarmer6.getX()==FieldX&&BlackFarmer6.getY()==FieldY) {
			return true;
		}

		if(BlackFarmer7.getX()==FieldX&&BlackFarmer7.getY()==FieldY) {
			return true;
		}

		if(BlackFarmer8.getX()==FieldX&&BlackFarmer8.getY()==FieldY) {
			return true;
		}
		
		if(BlackTower1.getX()==FieldX&&BlackTower1.getY()==FieldY) {
			return true;
		}
		
		if(BlackTower2.getX()==FieldX&&BlackTower2.getY()==FieldY) {
			return true;
		}
		
		if(BlackRunner1.getX()==FieldX&&BlackRunner1.getY()==FieldY) {
			return true;
		}
		
		if(BlackRunner2.getX()==FieldX&&BlackRunner2.getY()==FieldY) {
			return true;
		}
		
		if(BlackHorse1.getX()==FieldX&&BlackHorse1.getY()==FieldY) {
			return true;
		}
		
		if(BlackHorse2.getX()==FieldX&&BlackHorse2.getY()==FieldY) {
			return true;
		}
		
		if(BlackQueen.getX()==FieldX&&BlackQueen.getY()==FieldY) {
			return true;
		}
		
		if(BlackKing.getX()==FieldX&&BlackKing.getY()==FieldY) {
			return true;
		}
		
		return false;
	}
	
	public static void killFiguresOnFieldForBlack(int X, int Y) {
		
		if(X==WhiteFarmer1.getX()&&Y==WhiteFarmer1.getY()) {
			WhiteFarmer1.setVisible(false);
			setField(WhiteFarmer1, 9, 0);
		 			return; 		}
		
		if(X==WhiteFarmer2.getX()&&Y==WhiteFarmer2.getY()) {
			WhiteFarmer2.setVisible(false);
			setField(WhiteFarmer2, 9, 0);
		 			return; 		}
		
		if(X==WhiteFarmer3.getX()&&Y==WhiteFarmer3.getY()) {
			WhiteFarmer3.setVisible(false);
			setField(WhiteFarmer3, 9, 0);
		 			return; 		}
		
		if(X==WhiteFarmer4.getX()&&Y==WhiteFarmer4.getY()) {
			WhiteFarmer4.setVisible(false);
			setField(WhiteFarmer4, 9, 0);
		 			return; 		}
			
		if(X==WhiteFarmer5.getX()&&Y==WhiteFarmer5.getY()) {
			WhiteFarmer5.setVisible(false);
			setField(WhiteFarmer5, 9, 0);
		 			return; 		}
		
		if(X==WhiteFarmer6.getX()&&Y==WhiteFarmer6.getY()) {
			WhiteFarmer6.setVisible(false);
			setField(WhiteFarmer6, 9, 0);
		 			return; 		}
		
		if(X==WhiteFarmer7.getX()&&Y==WhiteFarmer7.getY()) {
			WhiteFarmer7.setVisible(false);
			setField(WhiteFarmer7, 9, 0);
		 			return; 		}
		
		if(X==WhiteFarmer8.getX()&&Y==WhiteFarmer8.getY()) {
			WhiteFarmer8.setVisible(false);
			setField(WhiteFarmer8, 9, 0);
		 			return; 		}

		if(X==WhiteTower1.getX()&&Y==WhiteTower1.getY()) {
			WhiteTower1.setVisible(false);
			setField(WhiteTower1, 9, 0);
		 			return; 		}

		if(X==WhiteRunner1.getX()&&Y==WhiteRunner1.getY()) {
			WhiteRunner1.setVisible(false);
			setField(WhiteRunner1, 9, 0);
		 			return; 		}

		if(X==WhiteHorse1.getX()&&Y==WhiteHorse1.getY()) {
			WhiteHorse1.setVisible(false);
			setField(WhiteHorse1, 9, 0);
		 			return; 		}
		
		if(X==WhiteTower2.getX()&&Y==WhiteTower2.getY()) {
			WhiteTower2.setVisible(false);
			setField(WhiteTower2, 9, 0);
		 			return; 		}
		
		if(X==WhiteRunner2.getX()&&Y==WhiteRunner2.getY()) {
			WhiteRunner2.setVisible(false);
			setField(WhiteRunner2, 9, 0);
		 			return; 		}
		
		if(X==WhiteHorse2.getX()&&Y==WhiteHorse2.getY()) {
			WhiteHorse2.setVisible(false);
			setField(WhiteHorse2, 9, 0);
		 			return; 		}

		if(X==WhiteQueen.getX()&&Y==WhiteQueen.getY()) {
			WhiteQueen.setVisible(false);
			setField(WhiteQueen, 9, 0);
		 			return; 		}

		if(X==WhiteKing.getX()&&Y==WhiteKing.getY()) {
			WhiteKing.setVisible(false);
			setField(WhiteKing, 9, 0);
			showEndGameMenu("How?!"); 
		 	return; 		
		 	}
	}
	
	public static void killFiguresOnField(int X, int Y) {
		
		if(X==BlackFarmer1.getX()&&Y==BlackFarmer1.getY()) {
			BlackFarmer1.setVisible(false);
			setField(BlackFarmer1, 9, 0);
					return; 		}
		
		if(X==BlackFarmer2.getX()&&Y==BlackFarmer2.getY()) {
			BlackFarmer2.setVisible(false);
			setField(BlackFarmer2, 9, 0);
					return; 		}
		
		if(X==BlackFarmer3.getX()&&Y==BlackFarmer3.getY()) {
			BlackFarmer3.setVisible(false);
			setField(BlackFarmer3, 9, 0);
					return; 		}
		
		if(X==BlackFarmer4.getX()&&Y==BlackFarmer4.getY()) {
			BlackFarmer4.setVisible(false);
			setField(BlackFarmer4, 9, 0);
					return; 		}
			
		if(X==BlackFarmer5.getX()&&Y==BlackFarmer5.getY()) {
			BlackFarmer5.setVisible(false);
			setField(BlackFarmer5, 9, 0);
					return; 		}
		
		if(X==BlackFarmer6.getX()&&Y==BlackFarmer6.getY()) {
			BlackFarmer6.setVisible(false);
			setField(BlackFarmer6, 9, 0);
 					return; 		}
		
		if(X==BlackFarmer7.getX()&&Y==BlackFarmer7.getY()) {
			BlackFarmer7.setVisible(false);
			setField(BlackFarmer7, 9, 0);
 					return; 		}
		
		if(X==BlackFarmer8.getX()&&Y==BlackFarmer8.getY()) {
			BlackFarmer8.setVisible(false);
			setField(BlackFarmer8, 9, 0);
 					return; 		}
		
		if(X==BlackTower1.getX()&&Y==BlackTower1.getY()) {
			BlackTower1.setVisible(false);
			setField(BlackTower1, 9, 0);
		 			return; 		}

		if(X==BlackRunner1.getX()&&Y==BlackRunner1.getY()) {
			BlackRunner1.setVisible(false);
			setField(BlackRunner1, 9, 0);
		 			return; 		}

		if(X==BlackHorse1.getX()&&Y==BlackHorse1.getY()) {
			BlackHorse1.setVisible(false);
			setField(BlackHorse1, 9, 0);
		 			return; 		}
		
		if(X==BlackTower2.getX()&&Y==BlackTower2.getY()) {
			BlackTower2.setVisible(false);
			setField(BlackTower2, 9, 0);
		 			return; 		}
		
		if(X==BlackRunner2.getX()&&Y==BlackRunner2.getY()) {
			BlackRunner2.setVisible(false);
			setField(BlackRunner2, 9, 0);
		 			return; 		}
		
		if(X==BlackHorse2.getX()&&Y==BlackHorse2.getY()) {
			BlackHorse2.setVisible(false);
			setField(BlackHorse2, 9, 0);
		 			return; 		}

		if(X==BlackQueen.getX()&&Y==BlackQueen.getY()) {
			BlackQueen.setVisible(false);
			setField(BlackQueen, 9, 0);
		 			return; 		}

		if(X==BlackKing.getX()&&Y==BlackKing.getY()) {
			BlackKing.setVisible(false);
			setField(BlackKing, 9, 0);
			showEndGameMenu("How?!"); 
		 	return;
		 	
		 	}
	}
	
	public static void playPromote() throws UnsupportedAudioFileException, IOException, LineUnavailableException {

		File audio = new File("C:\\ProgramData\\Chess\\Sounds\\promote.wav");
		
		AudioInputStream audioStr = AudioSystem.getAudioInputStream(audio);
		Clip clip = AudioSystem.getClip();
		clip.open(audioStr);
		
		clip.start();
		
	}
	
	public static void playCheckmate() throws UnsupportedAudioFileException, IOException, LineUnavailableException {

		File audio = new File("C:\\ProgramData\\Chess\\Sounds\\move-check.wav");
		
		AudioInputStream audioStr = AudioSystem.getAudioInputStream(audio);
		Clip clip = AudioSystem.getClip();
		clip.open(audioStr);
		
		clip.start();
		
	}
	
	public static void playInvalidMove() throws UnsupportedAudioFileException, IOException, LineUnavailableException {

		File audio = new File("C:\\ProgramData\\Chess\\Sounds\\invalid-move.wav");
		
		AudioInputStream audioStr = AudioSystem.getAudioInputStream(audio);
		Clip clip = AudioSystem.getClip();
		clip.open(audioStr);
		
		clip.start();
		
	}
	
	public static void playCastle() throws UnsupportedAudioFileException, IOException, LineUnavailableException {

		File audio = new File("C:\\ProgramData\\Chess\\Sounds\\castle.wav");
		
		AudioInputStream audioStr = AudioSystem.getAudioInputStream(audio);
		Clip clip = AudioSystem.getClip();
		clip.open(audioStr);
		
		clip.start();
		
	}
	
	public static void playFigureKilled() throws UnsupportedAudioFileException, IOException, LineUnavailableException {

		File audio = new File("C:\\ProgramData\\Chess\\Sounds\\figure-killed.wav");
		
		AudioInputStream audioStr = AudioSystem.getAudioInputStream(audio);
		Clip clip = AudioSystem.getClip();
		clip.open(audioStr);
		
		clip.start();
		
	}
	
	public static void playFigureMoved() throws UnsupportedAudioFileException, IOException, LineUnavailableException {
		
		File audio = new File("C:\\ProgramData\\Chess\\Sounds\\figure-moved.wav");
		
		AudioInputStream audioStr = AudioSystem.getAudioInputStream(audio);
		Clip clip = AudioSystem.getClip();
		clip.open(audioStr);
		
		clip.start();
		
	}
	
	public static void loadFigures() {
		
		WhiteFarmerModel = new ImageIcon("C:\\ProgramData\\Chess\\Images\\White-Farmer.png");
		WhiteHorseModel = new ImageIcon("C:\\ProgramData\\Chess\\Images\\White-Horse.png");
		WhiteKingModel = new ImageIcon("C:\\ProgramData\\Chess\\Images\\White-King.png");
		WhiteQueenModel = new ImageIcon("C:\\ProgramData\\Chess\\Images\\White-Queen.png");
		WhiteRunnerModel = new ImageIcon("C:\\ProgramData\\Chess\\Images\\White-Runner.png");
		WhiteTowerModel = new ImageIcon("C:\\ProgramData\\Chess\\Images\\White-Tower.png");
		
		BlackFarmerModel = new ImageIcon("C:\\ProgramData\\Chess\\Images\\Black-Farmer.png");
		BlackHorseModel = new ImageIcon("C:\\ProgramData\\Chess\\Images\\Black-Horse.png");
		BlackKingModel = new ImageIcon("C:\\ProgramData\\Chess\\Images\\Black-King.png");
		BlackQueenModel = new ImageIcon("C:\\ProgramData\\Chess\\Images\\Black-Queen.png");
		BlackRunnerModel = new ImageIcon("C:\\ProgramData\\Chess\\Images\\Black-Runner.png");
		BlackTowerModel = new ImageIcon("C:\\ProgramData\\Chess\\Images\\Black-Tower.png");
	}
	
	public static void AddFieldNames(JFrame frame) {
		
		JLabel label[] = new JLabel[16];
		
		boolean white = false;
		
		for(int x = 5; x <= 530; x=x+75) {
			
			int v = (x-5)/75;
			
			label[v] = new JLabel(setAlphabeticName(v+1));
			label[v].setFont(new Font("",Font.PLAIN, 18));
			label[v].setBounds(x+55, 563, 50, 50);
			
			if(white) {
				label[v].setForeground(Color.DARK_GRAY);
			} else {
				label[v].setForeground(new Color(140,100,50));
			}
			
			white=!white;
			
			LayeredPane.add(label[v], Integer.valueOf(1));
			
		}
		
		for(int y = 5; y <= 530; y=y+75) {
			
			int v = (y-5)/75;
			
			label[v+8] = new JLabel(8-v+"");
			label[v+8].setFont(new Font("",Font.PLAIN, 18));
			label[v+8].setBounds(4, y-17, 50, 50);
			
			if(!white) {
				label[v+8].setForeground(Color.DARK_GRAY);
			} else {
				label[v+8].setForeground(new Color(140,100,50));
			}
			
			white=!white;

			LayeredPane.add(label[v+8], Integer.valueOf(1));
			
		}
		
	}
	
	public static String setAlphabeticName(int v) {
		
		switch(v) {
		
		case 1: 
			
			return "a";
			
		case 2: 
			
			return "b";
			
		case 3: 
			
			return "c";
			
		case 4: 
			
			return "d";
			
		case 5: 
			
			return "e";
			
		case 6: 
			
			return "f";
			
		case 7: 
			
			return "g";
			
		case 8: 
			
			return "h";
		
		
		}
		
		System.err.println(v);
		return "/";
		
	}
	
	public static void ResetPositionToLastSaved(JPanel Obj) {
		
		Obj.setBounds(LastSavedField[0]+5,LastSavedField[1], 70, 70);
		
	}

	public static void AddFigures(JFrame frame) {
		
		loadFigures();

		LayeredPane.add(WhiteKing(frame), Integer.valueOf(3));
		LayeredPane.add(BlackKing(frame), Integer.valueOf(2));
		
		LayeredPane.add(WhiteTower1(frame), Integer.valueOf(3));
		LayeredPane.add(WhiteTower2(frame), Integer.valueOf(3));

		LayeredPane.add(WhiteRunner1(frame), Integer.valueOf(3));
		LayeredPane.add(WhiteRunner2(frame), Integer.valueOf(3));

		LayeredPane.add(WhiteHorse1(frame), Integer.valueOf(3));
		LayeredPane.add(WhiteHorse2(frame), Integer.valueOf(3));
		
		LayeredPane.add(WhiteQueen(frame), Integer.valueOf(3));
		
		LayeredPane.add(WhiteFarmer1(frame), Integer.valueOf(3));
		LayeredPane.add(WhiteFarmer2(frame), Integer.valueOf(3));
		LayeredPane.add(WhiteFarmer3(frame), Integer.valueOf(3));
		LayeredPane.add(WhiteFarmer4(frame), Integer.valueOf(3));
		LayeredPane.add(WhiteFarmer5(frame), Integer.valueOf(3));
		LayeredPane.add(WhiteFarmer6(frame), Integer.valueOf(3));
		LayeredPane.add(WhiteFarmer7(frame), Integer.valueOf(3));
		LayeredPane.add(WhiteFarmer8(frame), Integer.valueOf(3));
		
		LayeredPane.add(BlackTower1(frame), Integer.valueOf(2));
		LayeredPane.add(BlackTower2(frame), Integer.valueOf(2));

		LayeredPane.add(BlackRunner1(frame), Integer.valueOf(2));
		LayeredPane.add(BlackRunner2(frame), Integer.valueOf(2));

		LayeredPane.add(BlackHorse1(frame), Integer.valueOf(2));
		LayeredPane.add(BlackHorse2(frame), Integer.valueOf(2));
		
		LayeredPane.add(BlackQueen(frame), Integer.valueOf(2));
		
		LayeredPane.add(BlackFarmer1(frame), Integer.valueOf(2));
		LayeredPane.add(BlackFarmer2(frame), Integer.valueOf(2));
		LayeredPane.add(BlackFarmer3(frame), Integer.valueOf(2));
		LayeredPane.add(BlackFarmer4(frame), Integer.valueOf(2));
		LayeredPane.add(BlackFarmer5(frame), Integer.valueOf(2));
		LayeredPane.add(BlackFarmer6(frame), Integer.valueOf(2));
		LayeredPane.add(BlackFarmer7(frame), Integer.valueOf(2));
		LayeredPane.add(BlackFarmer8(frame), Integer.valueOf(2));
		
	}
	
	public static void setObject(JFrame frame, JLabel Obj) {
		if(!MenuVisible&&!DeactivateInput) {
			
			PointerInfo a = MouseInfo.getPointerInfo();
			Point b = a.getLocation();
			int x = (int) b.getX() - frame.getX();
			int y = (int) b.getY() - frame.getY();
			
			LayeredPane.add(Obj, JLayeredPane.POPUP_LAYER);
			Obj.setLocation(x-43,y-65);
			
			if(x-43<0) {
				Obj.setLocation(0, y-65);
			} else if(x-43>533) {
				Obj.setLocation(533, y-65);
			}
			
			if(y-65<0) {
				Obj.setLocation(Obj.getX(), 0);
			} else if(y-65>530) {
				Obj.setLocation(Obj.getX(), 530);
			}
			
		}
	}
	
	public static void FieldPreview(JFrame frame, MouseEvent e) {
		
		if(!inEndGameMenu&&!MenuVisible&&!GameStopped) {
		
		int xPos = (int) (e.getLocationOnScreen().getX() - frame.getLocation().getX() - 8);
		int yPos = (int) (e.getLocationOnScreen().getY() - frame.getLocation().getY() - 30);
		
		xPos = Math.max(10, Math.min(xPos, 590));
		yPos = Math.max(10, Math.min(yPos, 590));

		int fieldSize = 75;
		int xIndex = xPos / fieldSize;
		int yIndex = yPos / fieldSize;
		
		DefaultBorders();
		chessField[xIndex][yIndex].setBorder(new LineBorder(Color.YELLOW, 2));
		
		}
	}
	
	private static void DefaultBorders() {
		
		for(int y = 0; y < 9; y ++) {
			
			for(int x = 0; x < 9; x ++) {
				
				chessField[x][y].setBorder(BorderFactory.createLoweredBevelBorder());
				
			}
			
		}
		
	}

	public static JLabel WhiteFarmer1(JFrame frame) {
		
		WhiteFarmer1 = new JLabel("");
		setField(WhiteFarmer1, 1, 2);
		WhiteFarmer1.setIcon(WhiteFarmerModel);
		WhiteFarmer1.addMouseMotionListener(new MouseMotionListener() {
			
				@Override
				public void mouseDragged(MouseEvent e) {
					if ((e.getModifiersEx() & MouseEvent.BUTTON1_DOWN_MASK) != 0) {
						setObject(frame, WhiteFarmer1);
						FieldPreview(frame, e);
					}
				}
			
				@Override
				public void mouseMoved(MouseEvent e) {
								
				}
							
							
			});
		WhiteFarmer1.addMouseListener(Position(WhiteFarmer1, frame));
		
		return WhiteFarmer1;
	}
	
	public static JLabel WhiteFarmer2(JFrame frame) {
		
		WhiteFarmer2 = new JLabel("");
		setField(WhiteFarmer2, 2, 2);
		WhiteFarmer2.setIcon(WhiteFarmerModel);
		WhiteFarmer2.addMouseMotionListener(new MouseMotionListener() {
			
				@Override
				public void mouseDragged(MouseEvent e) {
					if ((e.getModifiersEx() & MouseEvent.BUTTON1_DOWN_MASK) != 0) {
					setObject(frame, WhiteFarmer2);
					FieldPreview(frame, e);
					}
				}
			
				@Override
				public void mouseMoved(MouseEvent e) {
								
				}
							
							
			});
		
		WhiteFarmer2.addMouseListener(Position(WhiteFarmer2, frame));
		
		return WhiteFarmer2;
	}

	public static JLabel WhiteFarmer3(JFrame frame) {
			
			WhiteFarmer3 = new JLabel("");
			setField(WhiteFarmer3, 3, 2);
			WhiteFarmer3.setIcon(WhiteFarmerModel);
			WhiteFarmer3.addMouseMotionListener(new MouseMotionListener() {
				
					@Override
					public void mouseDragged(MouseEvent e) {
						if ((e.getModifiersEx() & MouseEvent.BUTTON1_DOWN_MASK) != 0) {
						setObject(frame, WhiteFarmer3);
						FieldPreview(frame, e);
						}
					}
				
					@Override
					public void mouseMoved(MouseEvent e) {
									
					}
								
								
				});
			
			WhiteFarmer3.addMouseListener(Position(WhiteFarmer3, frame));
			
			return WhiteFarmer3;
		}
	
	public static JLabel WhiteFarmer4(JFrame frame) {
		
		WhiteFarmer4 = new JLabel("");
		setField(WhiteFarmer4, 4, 2);
		WhiteFarmer4.setIcon(WhiteFarmerModel);
		WhiteFarmer4.addMouseMotionListener(new MouseMotionListener() {
			
				@Override
				public void mouseDragged(MouseEvent e) {
					if ((e.getModifiersEx() & MouseEvent.BUTTON1_DOWN_MASK) != 0) {
					setObject(frame, WhiteFarmer4);
					FieldPreview(frame, e);
					}
				}
			
				@Override
				public void mouseMoved(MouseEvent e) {
								
				}
							
							
			});
		
		WhiteFarmer4.addMouseListener(Position(WhiteFarmer4, frame));
		
		return WhiteFarmer4;
	}
	
	public static JLabel WhiteFarmer5(JFrame frame) {
		
		WhiteFarmer5 = new JLabel("");
		setField(WhiteFarmer5, 5, 2);
		WhiteFarmer5.setIcon(WhiteFarmerModel);
		WhiteFarmer5.addMouseMotionListener(new MouseMotionListener() {
			
				@Override
				public void mouseDragged(MouseEvent e) {
					if ((e.getModifiersEx() & MouseEvent.BUTTON1_DOWN_MASK) != 0) {
					setObject(frame, WhiteFarmer5);
					FieldPreview(frame, e);
					}
				}
			
				@Override
				public void mouseMoved(MouseEvent e) {
								
				}
							
							
			});
		
		WhiteFarmer5.addMouseListener(Position(WhiteFarmer5, frame));
		
		return WhiteFarmer5;
	}
	
	public static JLabel WhiteFarmer6(JFrame frame) {
		
		WhiteFarmer6 = new JLabel("");
		setField(WhiteFarmer6, 6, 2);
		WhiteFarmer6.setIcon(WhiteFarmerModel);
		WhiteFarmer6.addMouseMotionListener(new MouseMotionListener() {
			
				@Override
				public void mouseDragged(MouseEvent e) {
					if ((e.getModifiersEx() & MouseEvent.BUTTON1_DOWN_MASK) != 0) {
					setObject(frame, WhiteFarmer6);
					FieldPreview(frame, e);
					}
				}
			
				@Override
				public void mouseMoved(MouseEvent e) {
								
				}
							
							
			});
		
		WhiteFarmer6.addMouseListener(Position(WhiteFarmer6, frame));
		
		return WhiteFarmer6;
	}
	
	public static JLabel WhiteFarmer7(JFrame frame) {
		
		WhiteFarmer7 = new JLabel("");
		setField(WhiteFarmer7, 7, 2);
		WhiteFarmer7.setIcon(WhiteFarmerModel);
		WhiteFarmer7.addMouseMotionListener(new MouseMotionListener() {
			
				@Override
				public void mouseDragged(MouseEvent e) {
					if ((e.getModifiersEx() & MouseEvent.BUTTON1_DOWN_MASK) != 0) {
					setObject(frame, WhiteFarmer7);
					FieldPreview(frame, e);
					}
				}
			
				@Override
				public void mouseMoved(MouseEvent e) {
								
				}
							
							
			});
		
		WhiteFarmer7.addMouseListener(Position(WhiteFarmer7, frame));
		
		return WhiteFarmer7;
	}
	
	public static JLabel WhiteFarmer8(JFrame frame) {
		
		WhiteFarmer8 = new JLabel("");
		setField(WhiteFarmer8, 8, 2);
		WhiteFarmer8.setIcon(WhiteFarmerModel);
		WhiteFarmer8.addMouseMotionListener(new MouseMotionListener() {
			
				@Override
				public void mouseDragged(MouseEvent e) {
					if ((e.getModifiersEx() & MouseEvent.BUTTON1_DOWN_MASK) != 0) {
					setObject(frame, WhiteFarmer8);
					FieldPreview(frame, e);
					}
				}
			
				@Override
				public void mouseMoved(MouseEvent e) {
								
				}
							
							
			});
		
		WhiteFarmer8.addMouseListener(Position(WhiteFarmer8, frame));
		
		return WhiteFarmer8;
	}
	
	public static JLabel WhiteTower1(JFrame frame) {
		
		WhiteTower1 = new JLabel("");
		setField(WhiteTower1, 1, 1);
		WhiteTower1.setIcon(WhiteTowerModel);
		WhiteTower1.addMouseMotionListener(new MouseMotionListener() {
			
				@Override
				public void mouseDragged(MouseEvent e) {
					if ((e.getModifiersEx() & MouseEvent.BUTTON1_DOWN_MASK) != 0) {
					setObject(frame, WhiteTower1);
					FieldPreview(frame, e);
					}
				}
			
				@Override
				public void mouseMoved(MouseEvent e) {
								
				}
							
							
			});
		
		WhiteTower1.addMouseListener(Position(WhiteTower1, frame));
		
		return WhiteTower1;
	}
	
	public static JLabel WhiteTower2(JFrame frame) {
			
		WhiteTower2 = new JLabel("");
		setField(WhiteTower2, 8, 1);
		WhiteTower2.setIcon(WhiteTowerModel);
		WhiteTower2.addMouseMotionListener(new MouseMotionListener() {
				
				@Override
				public void mouseDragged(MouseEvent e) {
					if ((e.getModifiersEx() & MouseEvent.BUTTON1_DOWN_MASK) != 0) {
					setObject(frame, WhiteTower2);
					FieldPreview(frame, e);
					}
				}
				
				@Override
				public void mouseMoved(MouseEvent e) {
									
				}
								
								
			});
			
		WhiteTower2.addMouseListener(Position(WhiteTower2, frame));
			
		return WhiteTower2;
	}
	
	public static JLabel WhiteRunner1(JFrame frame) {
		
		WhiteRunner1 = new JLabel("");
		setField(WhiteRunner1, 3, 1);
		WhiteRunner1.setIcon(WhiteRunnerModel);
		WhiteRunner1.addMouseMotionListener(new MouseMotionListener() {
			
				@Override
				public void mouseDragged(MouseEvent e) {
					if ((e.getModifiersEx() & MouseEvent.BUTTON1_DOWN_MASK) != 0) {
					setObject(frame, WhiteRunner1);
					FieldPreview(frame, e);
					}
				}
			
				@Override
				public void mouseMoved(MouseEvent e) {
								
				}
							
							
			});
		
		WhiteRunner1.addMouseListener(Position(WhiteRunner1, frame));
		
		return WhiteRunner1;
		
	}
	
	public static JLabel WhiteRunner2(JFrame frame) {
		
		WhiteRunner2 = new JLabel("");
		setField(WhiteRunner2, 6, 1);
		WhiteRunner2.setIcon(WhiteRunnerModel);
		WhiteRunner2.addMouseMotionListener(new MouseMotionListener() {
			
				@Override
				public void mouseDragged(MouseEvent e) {
					if ((e.getModifiersEx() & MouseEvent.BUTTON1_DOWN_MASK) != 0) {
					setObject(frame, WhiteRunner2);
					FieldPreview(frame, e);
					}
				}
			
				@Override
				public void mouseMoved(MouseEvent e) {
								
				}
							
							
			});
		
		WhiteRunner2.addMouseListener(Position(WhiteRunner2, frame));
		
		return WhiteRunner2;
		
	}
	
	public static JLabel WhiteHorse1(JFrame frame) {
		
		WhiteHorse1 = new JLabel("");
		setField(WhiteHorse1, 2, 1);
		WhiteHorse1.setIcon(WhiteHorseModel);
		WhiteHorse1.addMouseMotionListener(new MouseMotionListener() {
			
				@Override
				public void mouseDragged(MouseEvent e) {
					if ((e.getModifiersEx() & MouseEvent.BUTTON1_DOWN_MASK) != 0) {
					setObject(frame, WhiteHorse1);
					FieldPreview(frame, e);
					}
				}
			
				@Override
				public void mouseMoved(MouseEvent e) {
								
				}
							
							
			});
		
		WhiteHorse1.addMouseListener(Position(WhiteHorse1, frame));
		
		return WhiteHorse1;
		
	}
	
	public static JLabel WhiteHorse2(JFrame frame) {
		
		WhiteHorse2 = new JLabel("");
		setField(WhiteHorse2, 7, 1);
		WhiteHorse2.setIcon(WhiteHorseModel);
		WhiteHorse2.addMouseMotionListener(new MouseMotionListener() {
			
				@Override
				public void mouseDragged(MouseEvent e) {
					if ((e.getModifiersEx() & MouseEvent.BUTTON1_DOWN_MASK) != 0) {
					setObject(frame, WhiteHorse2);
					FieldPreview(frame, e);
					}
				}
			
				@Override
				public void mouseMoved(MouseEvent e) {
								
				}
							
							
			});
		
		WhiteHorse2.addMouseListener(Position(WhiteHorse2, frame));
		
		return WhiteHorse2;
		
	}
	
	public static JLabel WhiteKing(JFrame frame) {
		
		WhiteKing = new JLabel("");
		setField(WhiteKing, 5, 1);
		WhiteKing.setIcon(WhiteKingModel);
		WhiteKing.addMouseMotionListener(new MouseMotionListener() {
			
				@Override
				public void mouseDragged(MouseEvent e) {
					if ((e.getModifiersEx() & MouseEvent.BUTTON1_DOWN_MASK) != 0) {
					setObject(frame, WhiteKing);
					FieldPreview(frame, e);
					}
				}
			
				@Override
				public void mouseMoved(MouseEvent e) {
								
				}
							
							
			});
		
		WhiteKing.addMouseListener(Position(WhiteKing, frame));
		
		return WhiteKing;
		
	}
	
	public static JLabel WhiteQueen(JFrame frame) {
		
		WhiteQueen = new JLabel("");
		setField(WhiteQueen, 4, 1);
		WhiteQueen.setIcon(WhiteQueenModel);
		WhiteQueen.addMouseMotionListener(new MouseMotionListener() {
			
				@Override
				public void mouseDragged(MouseEvent e) {
					if ((e.getModifiersEx() & MouseEvent.BUTTON1_DOWN_MASK) != 0) {
					setObject(frame, WhiteQueen);
					FieldPreview(frame, e);
					}
				}
			
				@Override
				public void mouseMoved(MouseEvent e) {
								
				}
							
							
			});
		
		WhiteQueen.addMouseListener(Position(WhiteQueen, frame));
		
		return WhiteQueen;
		
	}
	

	public static JLabel BlackFarmer1(JFrame frame) {
		
		BlackFarmer1 = new JLabel("");
		setField(BlackFarmer1, 1, 7);
		BlackFarmer1.setIcon(BlackFarmerModel);
		
		return BlackFarmer1;
	}
	
	public static JLabel BlackFarmer2(JFrame frame) {
			
			BlackFarmer2 = new JLabel("");
			setField(BlackFarmer2, 2, 7);
			BlackFarmer2.setIcon(BlackFarmerModel);
			
			return BlackFarmer2;
		}
	
	public static JLabel BlackFarmer3(JFrame frame) {
			
			BlackFarmer3 = new JLabel("");
			setField(BlackFarmer3, 3, 7);
			BlackFarmer3.setIcon(BlackFarmerModel);
			
			return BlackFarmer3;
		}
	
	public static JLabel BlackFarmer4(JFrame frame) {
		
		BlackFarmer4 = new JLabel("");
		setField(BlackFarmer4, 4, 7);
		BlackFarmer4.setIcon(BlackFarmerModel);
		
		return BlackFarmer4;
	}
	
	public static JLabel BlackFarmer5(JFrame frame) {
		
		BlackFarmer5 = new JLabel("");
		setField(BlackFarmer5, 5, 7);
		BlackFarmer5.setIcon(BlackFarmerModel);
		
		return BlackFarmer5;
	}
	
	public static JLabel BlackFarmer6(JFrame frame) {
		
		BlackFarmer6 = new JLabel("");
		setField(BlackFarmer6, 6, 7);
		BlackFarmer6.setIcon(BlackFarmerModel);
		
		return BlackFarmer6;
	}
	
	public static JLabel BlackFarmer7(JFrame frame) {
		
		BlackFarmer7 = new JLabel("");
		setField(BlackFarmer7, 7, 7);
		BlackFarmer7.setIcon(BlackFarmerModel);
		
		return BlackFarmer7;
	}

	public static JLabel BlackFarmer8(JFrame frame) {
		
		BlackFarmer8 = new JLabel("");
		setField(BlackFarmer8, 8, 7);
		BlackFarmer8.setIcon(BlackFarmerModel);
		
		return BlackFarmer8;
	}
	
	public static JLabel BlackTower1(JFrame frame) {
		
		BlackTower1 = new JLabel("");
		setField(BlackTower1, 1, 8);
		BlackTower1.setIcon(BlackTowerModel);
		
		return BlackTower1;
	}
	
	public static JLabel BlackTower2(JFrame frame) {
			
		BlackTower2 = new JLabel("");
		setField(BlackTower2, 8, 8);
		BlackTower2.setIcon(BlackTowerModel);
			
		return BlackTower2;
	}
	
	public static JLabel BlackRunner1(JFrame frame) {
		
		BlackRunner1 = new JLabel("");
		setField(BlackRunner1, 3, 8);
		BlackRunner1.setIcon(BlackRunnerModel);
		
		return BlackRunner1;
		
	}
	
	public static JLabel BlackRunner2(JFrame frame) {
		
		BlackRunner2 = new JLabel("");
		setField(BlackRunner2, 6, 8);
		BlackRunner2.setIcon(BlackRunnerModel);
		
		return BlackRunner2;
		
	}
	
	public static JLabel BlackHorse1(JFrame frame) {
		
		BlackHorse1 = new JLabel("");
		setField(BlackHorse1, 2, 8);
		BlackHorse1.setIcon(BlackHorseModel);
		
		return BlackHorse1;
		
	}
	
	public static JLabel BlackHorse2(JFrame frame) {
		
		BlackHorse2 = new JLabel("");
		setField(BlackHorse2, 7, 8);
		BlackHorse2.setIcon(BlackHorseModel);
		
		return BlackHorse2;
		
	}
	
	public static JLabel BlackKing(JFrame frame) {
		
		BlackKing = new JLabel("");
		setField(BlackKing, 5, 8);
		BlackKing.setIcon(BlackKingModel);
		
		return BlackKing;
		
	}
	
	public static JLabel BlackQueen(JFrame frame) {
		
		BlackQueen = new JLabel("");
		setField(BlackQueen, 4, 8);
		BlackQueen.setIcon(BlackQueenModel);
		
		return BlackQueen;
		
	}
	
}