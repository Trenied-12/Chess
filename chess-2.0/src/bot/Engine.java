package bot;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;

import java.io.File;

public class Engine {
    private Process engineProcess;
    private BufferedReader engineReader;
    
    public Engine() throws IOException {
    	
    	try {
	        engineProcess = Runtime.getRuntime().exec(getPathToStockfish());
	        engineReader = new BufferedReader(new InputStreamReader(engineProcess.getInputStream()));
	        sendCommand("uci");
    	} catch (java.io.IOException e) {
    		
    		engineProcess = Runtime.getRuntime().exec(getPathToStockfish());
	        engineReader = new BufferedReader(new InputStreamReader(engineProcess.getInputStream()));
	        sendCommand("uci");
    		System.out.println("bot error occured -> ignoring error and trying again");
    	}
    }

	public void sendCommand(String command) {
        try {
            engineProcess.getOutputStream().write((command + "\n").getBytes());
            engineProcess.getOutputStream().flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    public String getOutput() throws IOException {
        StringBuilder output = new StringBuilder();
        String line;
        while ((line = engineReader.readLine()) != null && !line.equals("uciok")) {
            output.append(line).append("\n");
            System.out.println(line);
        }
        return output.toString().trim();
    }

    public void stop() {
        try {
            engineProcess.destroy();
            engineReader.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
    public static String getPathToStockfish() {
    	
    	String filePath = "C:\\ProgramData\\Chess_2.0_Res\\Chess_2.0_Res\\engine\\chessEngine.exe";
        
        File executableFile = new File(filePath);
        
        if (!executableFile.exists()) {
            System.err.println("File not found. -> " + executableFile.getAbsolutePath());
        }
    	
        return filePath;
    }
    
    public String getBestMove(String FEN, int Strenght) throws IOException {
        Engine stockfish = new Engine();
        
        stockfish.sendCommand("position fen " + FEN);
        stockfish.sendCommand("go depth " + Strenght);
        
        String bestMoveOutput = stockfish.waitForBestMoveOutput();
        return bestMoveOutput;
    }
    
    public String waitForBestMoveOutput() throws IOException {
        String line;
        while ((line = engineReader.readLine()) != null) {
            if (line.startsWith("bestmove")) {
                return line;
            }
        }
        return "";
    }
}
