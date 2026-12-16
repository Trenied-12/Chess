package chess;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.URL;
import java.net.URLConnection;
import java.net.UnknownHostException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import javax.swing.BorderFactory;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;

import org.json.JSONObject;
import org.json.JSONTokener;

import java.awt.Desktop;
import java.net.InetAddress;
import java.net.URI;
import java.net.URISyntaxException;

public class FileManager {
	public boolean Update = false;
	public static String UpdatePath = "";
	String DownloadSize = "0";

	String pathToJson = "C:/ProgramData/UserData_Chess.json";
	
	String totalPlayerRating = "0";
	String totalPeakRating = "0";
	String singlePeakRating = "0";
	String bestBeatenBotRating = "0";
	String gamesPlayed = "0";
	String gamesWon = "0";
	String drawGamesCount = "0";
	String fastestGameDuration = "0";
	String longestGameDuration = "0";
	String averageMovesPerGame = "0";
	String ProgramPath = "";
	
	public void setLocalUserData() {
		File jsonFile = new File(pathToJson);
		
		if (jsonFile.exists()) {
        	readJsonFile(jsonFile);
        } else {
            createNewJsonFile(jsonFile);
        }
		
	}
	
	public String getProgramPath() {
        String jarFilePath = FileManager.class.getProtectionDomain()
                .getCodeSource().getLocation().getPath();

        String[] pathParts = jarFilePath.split("/");
        String jarFileName = pathParts[pathParts.length - 1];
		
		return System.getProperty("user.dir") + "\\" + jarFileName;
	}
	
	@SuppressWarnings("static-access")
	public void saveData() {
		
		CreateField CF = new CreateField();
		
		totalPlayerRating = CF.totalPlayerRating;
		totalPeakRating = CF.totalPeakRating;
		singlePeakRating = CF.singlePeakRating;
		bestBeatenBotRating = CF.bestBeatenBotRating;
		gamesPlayed = CF.gamesPlayed;
		gamesWon = CF.gamesWon;
		drawGamesCount = CF.drawGamesCount;
		fastestGameDuration = CF.fastestGameDuration;
		longestGameDuration = CF.longestGameDuration;
		averageMovesPerGame = CF.averageMovesPerGame;
		ProgramPath = "";
		
		File jsonFile = new File(pathToJson);
		createNewJsonFile(jsonFile);
	}
	
	@SuppressWarnings("static-access")
	public void saveDataBeforeUpdate() {
		
		CreateField CF = new CreateField();
		
		totalPlayerRating = CF.totalPlayerRating;
		totalPeakRating = CF.totalPeakRating;
		singlePeakRating = CF.singlePeakRating;
		bestBeatenBotRating = CF.bestBeatenBotRating;
		gamesPlayed = CF.gamesPlayed;
		gamesWon = CF.gamesWon;
		drawGamesCount = CF.drawGamesCount;
		fastestGameDuration = CF.fastestGameDuration;
		longestGameDuration = CF.longestGameDuration;
		averageMovesPerGame = CF.averageMovesPerGame;
		ProgramPath = getProgramPath();
		
		File jsonFile = new File(pathToJson);
		createNewJsonFile(jsonFile);
		
	}
	
    public void readJsonFile(File jsonFile) {
        try (FileReader fileReader = new FileReader(jsonFile)) {
            JSONTokener tokener = new JSONTokener(fileReader);
            JSONObject jsonObject = new JSONObject(tokener);

            totalPlayerRating = jsonObject.getString("totalPlayerRating");
            totalPeakRating = jsonObject.getString("totalPeakRating");
            singlePeakRating = jsonObject.getString("singlePeakRating");
            bestBeatenBotRating = jsonObject.getString("bestBeatenBotRating");
            gamesPlayed = jsonObject.getString("gamesPlayed");
            gamesWon = jsonObject.getString("gamesWon");
            drawGamesCount = jsonObject.getString("drawGamesCount");
            fastestGameDuration = jsonObject.getString("fastestGameDuration");
            longestGameDuration = jsonObject.getString("longestGameDuration");
            averageMovesPerGame = jsonObject.getString("averageMovesPerGame");
            ProgramPath = jsonObject.getString("programPath");
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
	
    public void createNewJsonFile(File jsonFile) {
        try {
            jsonFile.getParentFile().mkdirs();
            
            JSONObject jsonObject = new JSONObject();
            jsonObject.put("totalPlayerRating", totalPlayerRating);
            jsonObject.put("totalPeakRating", totalPeakRating);
            jsonObject.put("singlePeakRating", singlePeakRating);
            jsonObject.put("bestBeatenBotRating", bestBeatenBotRating);
            jsonObject.put("gamesPlayed", gamesPlayed);
            jsonObject.put("gamesWon", gamesWon);
            jsonObject.put("drawGamesCount", drawGamesCount);
            jsonObject.put("fastestGameDuration", fastestGameDuration);
            jsonObject.put("longestGameDuration", longestGameDuration);
            jsonObject.put("averageMovesPerGame", averageMovesPerGame);
            jsonObject.put("programPath", ProgramPath);
            
            try (FileWriter fileWriter = new FileWriter(jsonFile)) {
                fileWriter.write(jsonObject.toString());
            }
            
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

	public boolean hasConnection() {
		
		try {
            InetAddress address = InetAddress.getByName("www.google.com");
            return address.isReachable(10000);
        } catch (IOException e) {
            return false;
        }
		
	}
	
	public void DownloadFiles() {
		
		String folderPath = "C:\\ProgramData\\Chess";

        File folder = new File(folderPath);

        if (!folder.exists() || !folder.isDirectory()) {
		
			String downloadUrl = "https://github.com/Trenied-12/Chess/raw/main/Chess.zip";
	        String destinationPath = "C:\\ProgramData";
	        
	        try {
	            URL url = new URL(downloadUrl);
	            Path tempDirectory = Files.createTempDirectory("tempDownload");
	            Path downloadedFilePath = tempDirectory.resolve("Chess.zip");
	            
	            Files.copy(url.openStream(), downloadedFilePath, StandardCopyOption.REPLACE_EXISTING);
	            
	            Path destinationDirectory = Paths.get(destinationPath);
	            try (ZipInputStream zipInputStream = new ZipInputStream(new FileInputStream(downloadedFilePath.toFile()))) {
	                ZipEntry entry;
	                while ((entry = zipInputStream.getNextEntry()) != null) {
	                    Path entryPath = destinationDirectory.resolve(entry.getName());
	                    if (entry.isDirectory()) {
	                        Files.createDirectories(entryPath);
	                    } else {
	                        Files.copy(zipInputStream, entryPath, StandardCopyOption.REPLACE_EXISTING);
	                    }
	                    zipInputStream.closeEntry();
	                }
	            }
	            
	        } catch (IOException e) {
	            e.printStackTrace();
	        }

        }
		
	}
	
	public String getLatestVersion() {
		String version = "";

        try {
        	try {
        	
            URL url = new URL("https://raw.githubusercontent.com/Trenied-12/Chess/main/Versions.txt");
            URLConnection connection = url.openConnection();
            BufferedReader reader = new BufferedReader(new InputStreamReader(connection.getInputStream()));
            
            version = reader.readLine();

            reader.close();
        	} catch (UnknownHostException e1) {
        		System.err.println("Cant create connection to Git!");
        	}
        } catch (IOException e) {
        	
        }
        
        String[] TempLine = version.split("\"");
        
        try {
        	DownloadSize = TempLine[5];
        } catch (ArrayIndexOutOfBoundsException e) {
        	
        }
        
        try {
        UpdatePath = TempLine[3];
        version = TempLine[1];
        } catch (ArrayIndexOutOfBoundsException e) {
        	
        }
        
        return version;
    }
	
	public void RequestUpdate(JFrame frame, String currentVersion, String latestVersion, ImageIcon Image) {
		
		JDialog UW = new JDialog(frame, "Update", true);
		UW.setIconImage(Image.getImage());
		UW.setSize(450, 300);
		UW.setResizable(false);
		UW.setLocationRelativeTo(frame);
		UW.setLayout(null);
		UW.requestFocus();
		
		JPanel bg = new JPanel();
		bg.setBounds(0, 0, 450, 300);
		bg.setBackground(new Color(140,100,55));
		bg.setBorder(BorderFactory.createRaisedBevelBorder());
		bg.setLayout(null);
		
		JLabel infoLabel = new JLabel();
		infoLabel.setForeground(Color.white);
		infoLabel.setBounds(10, -55, 500, 300);
		infoLabel.setText("<html>A new version of the chess game is now available!<br><br>"
				+ "Latest Version:	" + latestVersion + "<br>"
				+ "Download Size: " + DownloadSize + "<br><br>"
				+ "Please click on 'Download' or visit my&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp;&nbsp; <br>repository to learn more.<html>");
		infoLabel.setFont(new Font("", Font.BOLD, 16));
		
		JLabel GitLink = new JLabel();
		GitLink.setForeground(Color.blue);
		GitLink.setBounds(300, 122, 60, 30);
		GitLink.setText("GitHub");
		GitLink.setFont(new Font("", Font.BOLD | Font.ITALIC, 16));
		GitLink.addMouseListener(new MouseListener() {

			@Override
			public void mouseClicked(MouseEvent e) {
				String url = "https://github.com/Trenied-12/Chess";
		        try {
		            Desktop.getDesktop().browse(new URI(url));
		        } catch (IOException | URISyntaxException e1) {
		            e1.printStackTrace();
		        }
			}

			@Override
			public void mousePressed(MouseEvent e) {
				
			}

			@Override
			public void mouseReleased(MouseEvent e) {
				
			}

			@Override
			public void mouseEntered(MouseEvent e) {
				GitLink.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
			}

			@Override
			public void mouseExited(MouseEvent e) {
				GitLink.setCursor(Cursor.getDefaultCursor());
			}
			
		});
		
		JButton Cancel = new JButton();
		Cancel.setText("Not now"); 
		Cancel.setBounds(72, 210, 140, 38);
		Cancel.setFocusable(false);
		Cancel.setFont(new Font("",Font.PLAIN, 18));
		Cancel.setBackground(Color.DARK_GRAY);
		Cancel.setForeground(Color.white);
		Cancel.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				Update = false;
				UW.dispose();
			}
			
		});
		
		JButton Download = new JButton();
		Download.setText("Download"); 
		Download.setBounds(Cancel.getX() + Cancel.getWidth() + 10, Cancel.getY(), Cancel.getWidth(), Cancel.getHeight());
		Download.setFocusable(false);
		Download.setFont(new Font("",Font.PLAIN, 18));
		Download.setBackground(Color.DARK_GRAY);
		Download.setForeground(Color.white);
		Download.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				Update = true;
				UW.dispose();
			}
			
		});
		
		bg.add(Cancel);
		bg.add(Download);
		bg.add(GitLink);
		bg.add(infoLabel);
		
		UW.add(bg);
		UW.setVisible(true);
	}
	
	public void UpdateCompleted(JFrame frame, String currentVersion, String latestVersion, ImageIcon Image) {
		
		JDialog UW = new JDialog(frame, "Update Complete", true);
		UW.setIconImage(Image.getImage());
		UW.setSize(450, 215);
		UW.setResizable(false);
		UW.setLocationRelativeTo(frame);
		UW.setLayout(null);
		UW.requestFocus();
		
		JPanel bg = new JPanel();
		bg.setBounds(0, 0, 450, 300);
		bg.setBackground(new Color(140,100,55));
		bg.setBorder(BorderFactory.createRaisedBevelBorder());
		bg.setLayout(null);
		
		JLabel infoLabel = new JLabel();
		infoLabel.setForeground(Color.white);
		infoLabel.setBounds(10, -90, 500, 300);
		infoLabel.setText("<html>The latest update has been successfully downloaded <br>and installed!<br><br>"
				+ "Thank you for playing and supporting this project.<html>");
		infoLabel.setFont(new Font("", Font.BOLD, 16));
		
		JButton Play = new JButton();
		Play.setText("Play"); 
		Play.setBounds(72, 125, 280, 40);
		Play.setFocusable(false);
		Play.setFont(new Font("",Font.PLAIN, 18));
		Play.setBackground(Color.DARK_GRAY);
		Play.setForeground(Color.white);
		Play.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				UW.dispose();
			}
			
		});
		
		bg.add(Play);
		bg.add(infoLabel);
		
		UW.add(bg);
		UW.setVisible(true);
	}
	
	public void Update() {
		
        try {
        	
            String userHome = System.getProperty("user.home");
            Path downloadsDir = Path.of(userHome, "Downloads");
            Path downloadedJarPath = downloadsDir.resolve("Chess.jar");

            URL url = new URL(UpdatePath);
            try (InputStream in = url.openStream(); 
                 OutputStream out = Files.newOutputStream(downloadedJarPath)) {
                 Files.copy(in, downloadedJarPath, StandardCopyOption.REPLACE_EXISTING);
            }
            
            try {
	            File file = new File(downloadedJarPath.toString());   
	            
	            if(!Desktop.isDesktopSupported()) {  
	            	return;  
	            }
	            
	            if(file.exists()) {
	            	Desktop.getDesktop().open(file);
	            } 
            
        	} catch(Exception e) {
            e.printStackTrace();
            }
            
        } catch (IOException e) {
            e.printStackTrace();
        }
		
	}
	
    public String getTotalPlayerRating() {
        return totalPlayerRating;
    }

    public String getTotalPeakRating() {
        return totalPeakRating;
    }

    public String getSinglePeakRating() {
        return singlePeakRating;
    }

    public String getBestBeatenBotRating() {
        return bestBeatenBotRating;
    }

    public String getGamesPlayed() {
        return gamesPlayed;
    }

    public String getGamesWon() {
        return gamesWon;
    }

    public String getDrawGamesCount() {
        return drawGamesCount;
    }

    public String getFastestGameDuration() {
        return fastestGameDuration;
    }

    public String getLongestGameDuration() {
        return longestGameDuration;
    }

    public String getAverageMovesPerGame() {
        return averageMovesPerGame;
    }
    
	public String getPreviousProgramPath() {
		return ProgramPath;
	}
	
}
