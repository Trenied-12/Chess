package system;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

import javax.swing.JOptionPane;

public class ReturnFunctions {
	
    public void checkForRes() {
        String programDataPath = System.getenv("ProgramData");
        String targetFolderPath = programDataPath + "\\Chess_2.0_Res";
        
        File targetFolder = new File(targetFolderPath);
        if (targetFolder.exists()) {
            System.out.println("Die Dateien befinden sich bereits im ProgramData-Ordner unter " + targetFolderPath);
            return;
        }
        
        String userHome = System.getProperty("user.home");
        String downloadFolderPath = userHome + "\\Downloads";

        String fileName = "Chess_2.0_Res.zip";

        File file = new File(downloadFolderPath, fileName);
        if (file.exists() && file.isFile()) {
            System.out.println("Die Datei " + fileName + " wurde im Download-Ordner gefunden.");

            try {
                if (!targetFolder.exists()) {
                    targetFolder.mkdirs();
                }

                unzipFile(file.getAbsolutePath(), targetFolderPath);
                System.out.println("Die Datei " + fileName + " wurde erfolgreich entpackt nach " + targetFolderPath);
                
                if (file.delete()) {
                    System.out.println("Die Datei " + fileName + " wurde erfolgreich gelöscht.");
                } else {
                    System.out.println("Die Datei " + fileName + " konnte nicht gelöscht werden.");
                	JOptionPane.showMessageDialog(null, "Error deleting the zip! Still able to start the game.", "Deleting Error", JOptionPane.WARNING_MESSAGE);
                }

            } catch (IOException e) {
            	System.out.println("Error unpacking the file " + fileName + ": " + e.getMessage());
            	JOptionPane.showMessageDialog(null, "Error unpacking the resources! Unable to start the game.", "Unpacking Error", JOptionPane.WARNING_MESSAGE);
            	Main.allowedToStart = false;
            }
        } else {
            System.out.println("Die Datei " + fileName + " wurde nicht im Download-Ordner gefunden.");
            JOptionPane.showMessageDialog(null, "Missing resources! Unable to start the game.", "Missing Resources", JOptionPane.WARNING_MESSAGE);
            Main.allowedToStart = false;
        }
    }

    private void unzipFile(String zipFilePath, String destDirectory) throws IOException {
        byte[] buffer = new byte[1024];
        ZipInputStream zis = new ZipInputStream(new FileInputStream(zipFilePath));
        ZipEntry zipEntry = zis.getNextEntry();
        while (zipEntry != null) {
            File newFile = newFile(destDirectory, zipEntry);
            if (zipEntry.isDirectory()) {
                newFile.mkdirs();
            } else {
                newFile.getParentFile().mkdirs();
                FileOutputStream fos = new FileOutputStream(newFile);
                int len;
                while ((len = zis.read(buffer)) > 0) {
                    fos.write(buffer, 0, len);
                }
                fos.close();
            }
            zipEntry = zis.getNextEntry();
        }
        zis.closeEntry();
        zis.close();
    }

    private File newFile(String destinationDir, ZipEntry zipEntry) throws IOException {
        File destDir = new File(destinationDir);
        File destFile = new File(destDir, zipEntry.getName());
        String destDirPath = destDir.getAbsolutePath();
        String destFilePath = destFile.getAbsolutePath();
        if (!destFilePath.startsWith(destDirPath + File.separator)) {
            JOptionPane.showMessageDialog(null, "Entry is outside of the target directory! Unable to start the game.", "Folder not found", JOptionPane.WARNING_MESSAGE);
            throw new IOException("Entry is outside of the target directory: " + zipEntry.getName());
        }
        return destFile;
    }
	
	public String getFEN(char fieldData[][], String forColor) {
	    StringBuilder FEN = new StringBuilder();
	    
	    for (int y = 0; y < 8; y++) {
	        int emptyCount = 0;
	        for (int x = 0; x < 8; x++) {
	            char piece = fieldData[x][y];

	            if (piece == 0) {
	                emptyCount++;
	            } else {
	                if (emptyCount > 0) {
	                    FEN.append(emptyCount);
	                    emptyCount = 0;
	                }
	                FEN.append(piece);
	            }
	        }
	        if (emptyCount > 0) {
	            FEN.append(emptyCount); // Anzahl der leeren Felder am Ende der Reihe
	        }

	        if (y < 7) {
	            FEN.append("/"); // Trennzeichen zwischen den Reihen, außer bei der letzten Reihe
	        }
	    }
	    
	    FEN.append(forColor);

	    // Hinzufügen von Informationen zu Rochaden, En-passant-Zügen, Halbzügen seit dem letzten Bauernzug
	    FEN.append("- - 0 1"); // Hier können spezifische Informationen eingefügt werden, wenn diese verfolgt werden

	    return FEN.toString();
	}
	
	public boolean isLowerCase(String str) {
		
		if (str.matches("[a-z]+")) {
			return true;
		}
		
		return false;
		
	}
	
	public boolean isUpperCase(String str) {
		
		if (str.matches("[A-Z]+")) {
			return true;
		}
		
		return false;
		
	}
	
	public boolean isValidMove(int startPosX, int startPosY, int targetPosX, int targetPosY, char fieldData[][]) {
		char currentFigure = fieldData[startPosX][startPosY];
			
		if(isValidField(currentFigure, startPosX, startPosY, targetPosX, targetPosY, fieldData)) {
			
			switch(currentFigure) {
				
				//White Figures
				
				case 'R': 
					
					return isValidRookMove(startPosX, startPosY, targetPosX, targetPosY, fieldData);
					
				case 'N': 
					
					return isValidKnightMove(startPosX, startPosY, targetPosX, targetPosY, fieldData);
					
				case 'B': 
					
					return isValidBishopMove(startPosX, startPosY, targetPosX, targetPosY, fieldData);
					
				case 'Q': 
					
					return isValidQueenMove(startPosX, startPosY, targetPosX, targetPosY, fieldData);
					
				case 'K': 
					
					return isValidKingMove(startPosX, startPosY, targetPosX, targetPosY, fieldData);
					
				case 'P': 
					
					return isValidWhitePawnMove(startPosX, startPosY, targetPosX, targetPosY, fieldData);
					
				//Black Figures
					
				case 'r': 
					
					return isValidRookMove(startPosX, startPosY, targetPosX, targetPosY, fieldData);
					
				case 'n': 
					
					return isValidKnightMove(startPosX, startPosY, targetPosX, targetPosY, fieldData);
					
				case 'b': 
					
					return isValidBishopMove(startPosX, startPosY, targetPosX, targetPosY, fieldData);
					
				case 'q': 
					
					return isValidQueenMove(startPosX, startPosY, targetPosX, targetPosY, fieldData);
					
				case 'k': 
					
					return isValidKingMove(startPosX, startPosY, targetPosX, targetPosY, fieldData);
					
				case 'p': 
					
					return isValidBlackPawnMove(startPosX, startPosY, targetPosX, targetPosY, fieldData);
					
				default: 
					System.err.println( "\"" + currentFigure + "\" could not be found!");
					break;
					
			}
		
		}
		
		return false;
	}
	
	public char[][] createNextField(int startPosX, int startPosY, int targetPosX, int targetPosY, char fieldData[][]) {
	    char[][] futureField = new char[fieldData.length][];
	    for (int i = 0; i < fieldData.length; i++) {
	        futureField[i] = fieldData[i].clone();
	    }
	    
	    futureField[targetPosX][targetPosY] = fieldData[startPosX][startPosY];
	    futureField[startPosX][startPosY] = 0;

	    return futureField;
	}
	
	public boolean whiteStandsInCheck(char fieldData[][]) {
	    int whiteKingX = -1;
	    int whiteKingY = -1;

	    for (int y = 0; y < 8; y++) {
	        for (int x = 0; x < 8; x++) {
	            if (fieldData[x][y] == 'K') {
	                whiteKingX = x;
	                whiteKingY = y;
	                break;
	            }
	        }
	        if (whiteKingX != -1) break;
	    }
	    
	    for (int y = 0; y < 8; y++) {
	        for (int x = 0; x < 8; x++) {
	            char currentPiece = fieldData[x][y];
	            if (Character.isLowerCase(currentPiece)) { // Schwarze Figur gefunden
	                // Überprüfen, ob die schwarze Figur eine legale Bewegung auf das Feld des weißen Königs machen kann
	                if (isValidMove(x, y, whiteKingX, whiteKingY, fieldData)) {
	                    return true; // Der weiße König steht im Schach
	                }
	            }
	        }
	    }

	    return false; // Der weiße König steht nicht im Schach
	}
	
	public boolean blackStandsInCheck(char fieldData[][]) {
		//TODO Gibt true zurück wenn der schwarze könig von einer weißn figur auf dem aktuellen brett (fieldData) geschlagen werden könnte
		
		
		
		return false;
	}
	
	public boolean isValidField(char currentFigure, int startPosX, int startPosY, int targetPosX, int targetPosY, char fieldData[][]) {
		
		if(isUpperCase(String.valueOf(currentFigure))) {
			
			return !whiteStandsInCheck(createNextField(startPosX, startPosY, targetPosX, targetPosY, fieldData));
			
		} else {
			
			return !blackStandsInCheck(createNextField(startPosX, startPosY, targetPosX, targetPosY, fieldData));
			
		}
		
	}
	
	public boolean isValidRookMove(int startPosX, int startPosY, int targetPosX, int targetPosY, char fieldData[][]) {
		
	    if (startPosX != targetPosX && startPosY != targetPosY) {
	        return false;
	    }
	    
	    int deltaX = Integer.compare(targetPosX, startPosX);
	    int deltaY = Integer.compare(targetPosY, startPosY);
	    int x = startPosX + deltaX;
	    int y = startPosY + deltaY;
	    while (x != targetPosX || y != targetPosY) {
	        if (fieldData[x][y] != 0) {
	            return false;
	        }
	        x += deltaX;
	        y += deltaY;
	    }

	    return true;
	}
	
	public boolean isValidKnightMove(int startPosX, int startPosY, int targetPosX, int targetPosY, char fieldData[][]) {
	    int deltaX = Math.abs(targetPosX - startPosX);
	    int deltaY = Math.abs(targetPosY - startPosY);
	    return (deltaX == 1 && deltaY == 2) || (deltaX == 2 && deltaY == 1);
	}
	
	public boolean isValidBishopMove(int startPosX, int startPosY, int targetPosX, int targetPosY, char fieldData[][]) {
	    if (Math.abs(targetPosX - startPosX) != Math.abs(targetPosY - startPosY)) {
	        return false;
	    }
	    
	    int deltaX = Integer.compare(targetPosX, startPosX);
	    int deltaY = Integer.compare(targetPosY, startPosY);
	    int x = startPosX + deltaX;
	    int y = startPosY + deltaY;
	    while (x != targetPosX || y != targetPosY) {
	        if (fieldData[x][y] != 0) {
	            return false;
	        }
	        x += deltaX;
	        y += deltaY;
	    }

	    return true;
	}
	
	public boolean isValidQueenMove(int startPosX, int startPosY, int targetPosX, int targetPosY, char fieldData[][]) {
		return isValidRookMove(startPosX, startPosY, targetPosX, targetPosY, fieldData) ||
		           isValidBishopMove(startPosX, startPosY, targetPosX, targetPosY, fieldData);
	}
	
	public boolean isValidKingMove(int startPosX, int startPosY, int targetPosX, int targetPosY, char fieldData[][]) {
	    int deltaX = Math.abs(targetPosX - startPosX);
	    int deltaY = Math.abs(targetPosY - startPosY);
	    return (deltaX <= 1 && deltaY <= 1);
	}
	
	public boolean isValidWhitePawnMove(int startPosX, int startPosY, int targetPosX, int targetPosY, char fieldData[][]) {
	    if (targetPosY >= startPosY) {
	        return false;
	    }
	    
	    if (targetPosY == startPosY - 1 && (targetPosX == startPosX - 1 || targetPosX == startPosX + 1)) {
	        if (fieldData[targetPosX][targetPosY] == 0) {
	            return false;
	        } else {
	            char targetPiece = fieldData[targetPosX][targetPosY];
	            if (Character.isLowerCase(targetPiece)) {
	            	if(targetPosY == 0) {
	            		Main.doPromote = true;
	            	}
	                return true;
	            } else {
	                return false;
	            }
	        }
	    }

	    if (startPosY == 6) {
	        if (fieldData[startPosX][startPosY - 1] != 0) {
	            return false;
	        }
	        
	        if (targetPosX != startPosX || (targetPosY != startPosY - 2 && targetPosY != startPosY - 1)) {
	            return false;
	        }
	    } else {
	        if (targetPosX != startPosX || targetPosY != startPosY - 1) {
	            return false;
	        }
	    }
	    
	    if (fieldData[targetPosX][targetPosY] != 0) {
	        return false;
	    }
	    
	    if(targetPosY == 0) {
    		Main.doPromote = true;
    	}

	    return true;
	}
	
	public boolean isValidBlackPawnMove(int startPosX, int startPosY, int targetPosX, int targetPosY, char fieldData[][]) {
	    if (targetPosY <= startPosY) {
	        return false;
	    }
	    
	    if (targetPosY == startPosY + 1 && (targetPosX == startPosX - 1 || targetPosX == startPosX + 1)) {
	        if (fieldData[targetPosX][targetPosY] == 0) {
	            return false;
	        } else {
	            char targetPiece = fieldData[targetPosX][targetPosY];
	            if (Character.isUpperCase(targetPiece)) {
	                return true;
	            } else {
	                return false;
	            }
	        }
	    }

	    if (startPosY == 1) {
	        if (fieldData[startPosX][startPosY + 1] != 0) {
	            return false;
	        }
	        
	        if (targetPosX != startPosX || (targetPosY != startPosY + 2 && targetPosY != startPosY + 1)) {
	            return false;
	        }
	    } else {
	        if (targetPosX != startPosX || targetPosY != startPosY + 1) {
	            return false;
	        }
	    }
	    
	    if (fieldData[targetPosX][targetPosY] != 0) {
	        return false;
	    }

	    return true;
	}
	
	public int[] getPoints(char fieldData[][]) {
		int figurePoints[] = {0, 0};
		
		for(int y = 0; y < 8; y ++) {
			for(int x = 0; x < 8; x ++) {
				
				switch(fieldData[x][y]) {
				
				//White Figures
				
				case 'R': 
					figurePoints[0] += 5;
					break;
					
				case 'N': 
					figurePoints[0] += 3;
					break;
					
				case 'B': 
					figurePoints[0] += 3;
					break;
					
				case 'Q': 
					figurePoints[0] += 9;
					break;
					
				case 'K': 
					//Empty
					break;
					
				case 'P': 
					figurePoints[0] += 1;
					break;
					
				//Black Figures
					
				case 'r': 
					figurePoints[1] += 5;
					break;
					
				case 'n': 
					figurePoints[1] += 3;
					break;
					
				case 'b': 
					figurePoints[1] += 3;
					break;
					
				case 'q': 
					figurePoints[1] += 9;
					break;
					
				case 'k': 
					//Empty
					break;
					
				case 'p': 
					figurePoints[1] += 1;
					break;
					
				case 0: 
					//Empty
					break; 
					
				default: 
					System.err.println(fieldData[x][y] + " could not be found in points calculation!");
					break;
					
				}
				
			}
			
		}
		
		return figurePoints;
	}
	
	public void printField(char fieldData[][]) {
		
		System.out.println();
		System.out.println();
		
		for(int y = 0; y < 8; y ++) {
			
			for(int x = 0; x < 8; x ++) {
				
				System.out.print(fieldData[x][y]);
				
			}
			
			System.out.println();
			
		}

		System.out.println();
		System.out.println();
		
	}
	
}
