package chess;

import java.util.Arrays;
import java.util.Random;

public class ChessAlgorithm {
	String FinalMove = "";
	
	int FarmerValue = 10;
	int TowerValue = 50;
	int HorseValue = 30;
	int RunnerValue = 30;
	int QueenValue = 90;
	int KingValue = 100000;
	
	CreateField CF;
  
	public String[] setAi(String fieldString, int BotLvl) {
  		String[] FinalOutput = fieldString.split(";");
  		
  		for(int i = 0; i < FinalOutput.length; i ++) {
            FinalOutput[i] = FinalOutput[i].replace("BT", "t");
            FinalOutput[i] = FinalOutput[i].replace("BH", "h");
            FinalOutput[i] = FinalOutput[i].replace("BR", "r");
            FinalOutput[i] = FinalOutput[i].replace("BQ", "q");
            FinalOutput[i] = FinalOutput[i].replace("BK", "k");
            FinalOutput[i] = FinalOutput[i].replace("BF", "f");
            
  			FinalOutput[i] = FinalOutput[i].replaceAll("W(T|H|R|Q|K|F)", "$1");
  		}
  		
  		try {
  			
  	  		int[][] BlackMoves = getBlackPossibleMoves(FinalOutput);
  	  		int[] DiffMoves = new int[BlackMoves.length];
  	  		
  	  		for(int i = 0; i < DiffMoves.length; i ++) {
  	  			DiffMoves[i] = Minimax(i, 2, FinalOutput, BlackMoves);
  	  		}

  	  		int[] FinalTemp = findIndexesOfMax(DiffMoves);
  	  		
  	  		
  	  		//TODO Not random, use the one with the most possible fields
  	  		Random random = new Random();
  	  		int num = FinalTemp[random.nextInt(FinalTemp.length)];
  	  		
  	  		FixMove(BlackMoves[num][0], (BlackMoves[num][1]), BlackMoves[num][2], (BlackMoves[num][3]), FinalOutput);
  	  		
  		} catch(ArrayIndexOutOfBoundsException e) {
  			
  		}
  		
  		//TODO possibleMoveAmountForWhite und getWhitePossibleMoves sowie getBlackPossibleMoves Bauern schlage züge einbauen
  		
  		return convertToDefaultFormat(FinalOutput);
  	}
	
	public int Minimax(int i, int depth, String[] StartField, int[][] ValidBlackMoves) {
		String[] EditedField = Move(ValidBlackMoves[i][0], (ValidBlackMoves[i][1]), ValidBlackMoves[i][2], (ValidBlackMoves[i][3]), StartField);
		
		int[][] CurrentWhiteMoves = getWhitePossibleMoves(EditedField);
	  	int[] DiffMoves = new int[CurrentWhiteMoves.length];
		
	  	if(DiffMoves.length>0) {
	  	
		  	for(int j = 0; j < DiffMoves.length; j ++) {
		  		if(depth>0) {
		  			DiffMoves[j] = Minimax2(j, depth, EditedField, CurrentWhiteMoves);
		  		} else {
		  			DiffMoves[j] = AnalysePosition(Move(CurrentWhiteMoves[j][0], (CurrentWhiteMoves[j][1]), CurrentWhiteMoves[j][2], (CurrentWhiteMoves[j][3]), EditedField));
		  		}
		  	}
		  	
		  	int highest = Integer.MAX_VALUE;
		  	for(int j = 0; j < DiffMoves.length; j ++) {
		  		if(DiffMoves[j]<highest) {
		  			highest = DiffMoves[j];
		  		}
		  	}
			
			return AnalysePosition(EditedField) + highest;
		
	  	} else {
	  		return AnalysePosition(EditedField);
	  	}
	}
	
	public int Minimax2(int i, int depth, String[] StartField, int[][] ValidWhiteMoves) {
		String[] EditedField = Move(ValidWhiteMoves[i][0], (ValidWhiteMoves[i][1]), ValidWhiteMoves[i][2], (ValidWhiteMoves[i][3]), StartField);
		
		int[][] CurrentBlackMoves = getBlackPossibleMoves(EditedField);
	  	int[] DiffMoves = new int[CurrentBlackMoves.length];
		
	  	if(DiffMoves.length>0) {
		  	
		  	for(int j = 0; j < DiffMoves.length; j ++) {
		  		if(depth>1) {
		  			DiffMoves[j] = Minimax3(j, depth, EditedField, CurrentBlackMoves);
		  		} else {
		  			DiffMoves[j] = AnalysePosition(Move(CurrentBlackMoves[j][0], (CurrentBlackMoves[j][1]), CurrentBlackMoves[j][2], (CurrentBlackMoves[j][3]), EditedField));
		  		}
		  	}
		  	
		  	int highest = Integer.MIN_VALUE;
		  	for(int j = 0; j < DiffMoves.length; j ++) {
		  		if(DiffMoves[j]>highest) {
		  			highest = DiffMoves[j];
		  		}
		  	}
			
			return AnalysePosition(EditedField) + highest;
		
	  	} else {
	  		return AnalysePosition(EditedField);
	  	}
	}
	
	public int Minimax3(int i, int depth, String[] StartField, int[][] ValidBlackMoves) {
		String[] EditedField = Move(ValidBlackMoves[i][0], (ValidBlackMoves[i][1]), ValidBlackMoves[i][2], (ValidBlackMoves[i][3]), StartField);
		
		int[][] CurrentWhiteMoves = getWhitePossibleMoves(EditedField);
	  	int[] DiffMoves = new int[CurrentWhiteMoves.length];
		
	  	if(DiffMoves.length>0) {
	  	
		  	for(int j = 0; j < DiffMoves.length; j ++) {
		  		if(depth>2) {
		  			if(CurrentWhiteMoves.length<35) {
		  				DiffMoves[j] = Minimax4(j, depth, EditedField, CurrentWhiteMoves);
		  			}
		  		} else {
		  			DiffMoves[j] = AnalysePosition(Move(CurrentWhiteMoves[j][0], (CurrentWhiteMoves[j][1]), CurrentWhiteMoves[j][2], (CurrentWhiteMoves[j][3]), EditedField));
		  		}
		  	}
		  	
		  	int highest = Integer.MAX_VALUE;
		  	for(int j = 0; j < DiffMoves.length; j ++) {
		  		if(DiffMoves[j]<highest) {
		  			highest = DiffMoves[j];
		  		}
		  	}
			
			return AnalysePosition(EditedField) + highest;
		
	  	} else {
	  		return AnalysePosition(EditedField);
	  	}
	}
	
	public int Minimax4(int i, int depth, String[] StartField, int[][] ValidWhiteMoves) {
		String[] EditedField = Move(ValidWhiteMoves[i][0], (ValidWhiteMoves[i][1]), ValidWhiteMoves[i][2], (ValidWhiteMoves[i][3]), StartField);
		
		int[][] CurrentBlackMoves = getBlackPossibleMoves(EditedField);
	  	int[] DiffMoves = new int[CurrentBlackMoves.length];
		
	  	if(DiffMoves.length>0) {
		  	
		  	for(int j = 0; j < DiffMoves.length; j ++) {
		  		if(depth>3) {
		  			DiffMoves[j] = Minimax5(j, depth, EditedField, CurrentBlackMoves);
		  		} else {
		  			DiffMoves[j] = AnalysePosition(Move(CurrentBlackMoves[j][0], (CurrentBlackMoves[j][1]), CurrentBlackMoves[j][2], (CurrentBlackMoves[j][3]), EditedField));
		  		}
		  	}
		  	
		  	int highest = Integer.MIN_VALUE;
		  	for(int j = 0; j < DiffMoves.length; j ++) {
		  		if(DiffMoves[j]>highest) {
		  			highest = DiffMoves[j];
		  		}
		  	}
			
			return AnalysePosition(EditedField) + highest;
		
	  	} else {
	  		return AnalysePosition(EditedField);
	  	}
	}
	
	public int Minimax5(int i, int depth, String[] StartField, int[][] ValidBlackMoves) {
		String[] EditedField = Move(ValidBlackMoves[i][0], (ValidBlackMoves[i][1]), ValidBlackMoves[i][2], (ValidBlackMoves[i][3]), StartField);
		
		int[][] CurrentWhiteMoves = getWhitePossibleMoves(EditedField);
	  	int[] DiffMoves = new int[CurrentWhiteMoves.length];
		
	  	if(DiffMoves.length>0) {
	  	
		  	for(int j = 0; j < DiffMoves.length; j ++) {
		  		if(depth>4) {
			  		DiffMoves[j] = Minimax6(j, depth, EditedField, CurrentWhiteMoves);
		  		} else {
		  			DiffMoves[j] = AnalysePosition(Move(CurrentWhiteMoves[j][0], (CurrentWhiteMoves[j][1]), CurrentWhiteMoves[j][2], (CurrentWhiteMoves[j][3]), EditedField));
		  		}
		  	}
		  	
		  	int highest = Integer.MAX_VALUE;
		  	for(int j = 0; j < DiffMoves.length; j ++) {
		  		if(DiffMoves[j]<highest) {
		  			highest = DiffMoves[j];
		  		}
		  	}
			
			return AnalysePosition(EditedField) + highest;
		
	  	} else {
	  		return AnalysePosition(EditedField);
	  	}
	}
	
	public int Minimax6(int i, int depth, String[] StartField, int[][] ValidWhiteMoves) {
		String[] EditedField = Move(ValidWhiteMoves[i][0], (ValidWhiteMoves[i][1]), ValidWhiteMoves[i][2], (ValidWhiteMoves[i][3]), StartField);
		
		int[][] CurrentBlackMoves = getBlackPossibleMoves(EditedField);
	  	int[] DiffMoves = new int[CurrentBlackMoves.length];
		
	  	if(DiffMoves.length>0) {
		  	
		  	for(int j = 0; j < DiffMoves.length; j ++) {
		  		if(depth>5) {
		  			DiffMoves[j] = Minimax7(j, depth, EditedField, CurrentBlackMoves);
		  		} else {
		  			DiffMoves[j] = AnalysePosition(Move(CurrentBlackMoves[j][0], (CurrentBlackMoves[j][1]), CurrentBlackMoves[j][2], (CurrentBlackMoves[j][3]), EditedField));
		  		}
		  	}
		  	
		  	int highest = Integer.MIN_VALUE;
		  	for(int j = 0; j < DiffMoves.length; j ++) {
		  		if(DiffMoves[j]>highest) {
		  			highest = DiffMoves[j];
		  		}
		  	}
			
			return AnalysePosition(EditedField) + highest;
		
	  	} else {
	  		return AnalysePosition(EditedField);
	  	}
	}
	
	public int Minimax7(int i, int depth, String[] StartField, int[][] ValidBlackMoves) {
		String[] EditedField = Move(ValidBlackMoves[i][0], (ValidBlackMoves[i][1]), ValidBlackMoves[i][2], (ValidBlackMoves[i][3]), StartField);
		
		int[][] CurrentWhiteMoves = getWhitePossibleMoves(EditedField);
	  	int[] DiffMoves = new int[CurrentWhiteMoves.length];
		
	  	if(DiffMoves.length>0) {
	  	
		  	for(int j = 0; j < DiffMoves.length; j ++) {
		  		if(depth>6) {
			  		DiffMoves[j] = Minimax8(j, depth, EditedField, CurrentWhiteMoves);
		  		} else {
		  			DiffMoves[j] = AnalysePosition(Move(CurrentWhiteMoves[j][0], (CurrentWhiteMoves[j][1]), CurrentWhiteMoves[j][2], (CurrentWhiteMoves[j][3]), EditedField));
		  		}
		  	}
		  	
		  	int highest = Integer.MAX_VALUE;
		  	for(int j = 0; j < DiffMoves.length; j ++) {
		  		if(DiffMoves[j]<highest) {
		  			highest = DiffMoves[j];
		  		}
		  	}
			
			return AnalysePosition(EditedField) + highest;
		
	  	} else {
	  		return AnalysePosition(EditedField);
	  	}
	}
	
	public int Minimax8(int i, int depth, String[] StartField, int[][] ValidWhiteMoves) {
		String[] EditedField = Move(ValidWhiteMoves[i][0], (ValidWhiteMoves[i][1]), ValidWhiteMoves[i][2], (ValidWhiteMoves[i][3]), StartField);
		
		int[][] CurrentBlackMoves = getBlackPossibleMoves(EditedField);
	  	int[] DiffMoves = new int[CurrentBlackMoves.length];
		
	  	if(DiffMoves.length>0) {
		  	
		  	for(int j = 0; j < DiffMoves.length; j ++) {
		  		DiffMoves[j] = AnalysePosition(Move(CurrentBlackMoves[j][0], (CurrentBlackMoves[j][1]), CurrentBlackMoves[j][2], (CurrentBlackMoves[j][3]), EditedField));
		  	}
		  	
		  	int highest = Integer.MIN_VALUE;
		  	for(int j = 0; j < DiffMoves.length; j ++) {
		  		if(DiffMoves[j]>highest) {
		  			highest = DiffMoves[j];
		  		}
		  	}
			
			return AnalysePosition(EditedField) + highest;
		
	  	} else {
	  		return AnalysePosition(EditedField);
	  	}
	}
	
	public boolean RemisMove() {
		
		//TODO wenn weiß nicht im schach steht und nichts setzen kann ohne sich ins schach zu stellen -> true
		
		return false;
	}
	
  	public int[] findIndexesOfMax(int[] DiffMoves) {
    	
  		int Max = Integer.MIN_VALUE;
  		
    	for(int i = 0; i < DiffMoves.length; i ++) {
    		if(Max<DiffMoves[i]) {
    			Max = DiffMoves[i];
    		}
    	}
    	
    	String BestIndex = "";
    	
    	for(int i = 0; i < DiffMoves.length; i ++) {
    		
    		if(DiffMoves[i]==Max) {
    			BestIndex = BestIndex + i + ";";
    		}
    		
    	}
    	
    	int[] FinalBestIndex = new int[BestIndex.split(";").length];
    	String[] BIS = BestIndex.split(";");
    	
    	try {
    	
	    	for(int i = 0; i < BestIndex.split(";").length; i ++) {
	    		FinalBestIndex[i] = Integer.valueOf(BIS[i]);
	    	}
    	
    	} catch (NumberFormatException e) {
			CreateField.Winner = "White Won";
			CreateField.GameEnd = true;
    	}
    	
		return FinalBestIndex;
	}

	public static int findIndexOfMax(int[] arr) {
        if (arr == null || arr.length == 0) {
            throw new IllegalArgumentException();
        }
        
        int max = arr[0];
        int maxIndex = 0;
        
        for (int i = 1; i < arr.length; i++) {
            if (arr[i] > max) {
                max = arr[i];
                maxIndex = i;
            }
        }
        
        return maxIndex;
    }
  	
	public String[] convertToSimple(String fieldString) {
		String[] FinalOutput = fieldString.split(";");
  		
  		for(int i = 0; i < FinalOutput.length; i ++) {
            FinalOutput[i] = FinalOutput[i].replace("BT", "t");
            FinalOutput[i] = FinalOutput[i].replace("BH", "h");
            FinalOutput[i] = FinalOutput[i].replace("BR", "r");
            FinalOutput[i] = FinalOutput[i].replace("BQ", "q");
            FinalOutput[i] = FinalOutput[i].replace("BK", "k");
            FinalOutput[i] = FinalOutput[i].replace("BF", "f");
            
  			FinalOutput[i] = FinalOutput[i].replaceAll("W(T|H|R|Q|K|F)", "$1");
  		}
  		return FinalOutput;
	}
	
  	public int[][] getBlackPossibleMoves(String[] finalOutput) {
  	    char[][] chessBoard = convertToCharArray(finalOutput);
  	    int[][] moves = new int[64][4];
  	    int moveCount = 0;

  	    for (int y = 0; y < 8; y++) {
  	        for (int x = 0; x < 8; x++) {
  	            char piece = chessBoard[x][y];
  	            
  	            if (Character.isLowerCase(piece)) {
  	                switch (Character.toLowerCase(piece)) {
  	                
	  	              case 'f':
	  	                int newfY = y + 1;
	  	                int newXLeft = x - 1;
	  	                int newXRight = x + 1;
	
	  	                if (newfY < 8 && chessBoard[x][newfY] == '\u0000'  && !BlackKingIsCheck(Move(x, y, x, newfY, finalOutput))) {
	  	                    moves[moveCount][0] = x;
	  	                    moves[moveCount][1] = y;
	  	                    moves[moveCount][2] = x;
	  	                    moves[moveCount][3] = newfY;
	  	                    moveCount++;
	
	  	                    if (y == 1 && chessBoard[x][y + 2] == '\u0000' && !BlackKingIsCheck(Move(x, y, x, y+2, finalOutput))) {
	  	                        moves[moveCount][0] = x;
	  	                        moves[moveCount][1] = y;
	  	                        moves[moveCount][2] = x;
	  	                        moves[moveCount][3] = y + 2;
	  	                        moveCount++;
	  	                    }
	
	  	                    if (newXLeft >= 0 && chessBoard[newXLeft][newfY] != '\u0000' && Character.isUpperCase(chessBoard[newXLeft][newfY])) {
	  	                    	if(!BlackKingIsCheck(Move(x, y, newXLeft, newfY, finalOutput))) {
		  	                        moves[moveCount][0] = x;
		  	                        moves[moveCount][1] = y;
		  	                        moves[moveCount][2] = newXLeft;
		  	                        moves[moveCount][3] = newfY;
		  	                        moveCount++;
	  	                    	}
	  	                    }
	
	  	                    if (newXRight < 8 && chessBoard[newXRight][newfY] != '\u0000' && Character.isUpperCase(chessBoard[newXRight][newfY])) {
	  	                    	if(!BlackKingIsCheck(Move(x, y, newXRight, newfY, finalOutput))) {
		  	                        moves[moveCount][0] = x;
		  	                        moves[moveCount][1] = y;
		  	                        moves[moveCount][2] = newXRight;
		  	                        moves[moveCount][3] = newfY;
		  	                        moveCount++;
		  	                    }
	  	                    }
	  	                }
	  	                
	  	                break;
	  	                
  	                    case 't':
	
  	                    	for (int newY = y + 1; newY < 8; newY++) {
  	                          char pieceAtNewPosition = chessBoard[x][newY];
  	                          if (pieceAtNewPosition == '\u0000' && !BlackKingIsCheck(Move(x, y, x, newY, finalOutput))) {
  	                              moves[moveCount][0] = x;
  	                              moves[moveCount][1] = y;
  	                              moves[moveCount][2] = x;
  	                              moves[moveCount][3] = newY;
  	                              moveCount++;
  	                          } else if (Character.isUpperCase(pieceAtNewPosition) && !BlackKingIsCheck(Move(x, y, x, newY, finalOutput))) {
  	                              moves[moveCount][0] = x;
  	                              moves[moveCount][1] = y;
  	                              moves[moveCount][2] = x;
  	                              moves[moveCount][3] = newY;
  	                              moveCount++;
  	                              break;
  	                          } else {
  	                              break;
  	                          }
  	                      }
  	                    	
  	                      for (int newY = y - 1; newY >= 0; newY--) {
  	                          char pieceAtNewPosition = chessBoard[x][newY];
  	                          if (pieceAtNewPosition == '\u0000' && !BlackKingIsCheck(Move(x, y, x, newY, finalOutput))) {
  	                              moves[moveCount][0] = x;
  	                              moves[moveCount][1] = y;
  	                              moves[moveCount][2] = x;
  	                              moves[moveCount][3] = newY;
  	                              moveCount++;
  	                          } else if (Character.isUpperCase(pieceAtNewPosition) && !BlackKingIsCheck(Move(x, y, x, newY, finalOutput))) {
  	                              moves[moveCount][0] = x;
  	                              moves[moveCount][1] = y;
  	                              moves[moveCount][2] = x;
  	                              moves[moveCount][3] = newY;
  	                              moveCount++;
  	                              break;
  	                          } else {
  	                              break;
  	                          }
  	                      }
  	                      
  	                      for (int newX = x + 1; newX < 8; newX++) {
  	                          char pieceAtNewPosition = chessBoard[newX][y];
  	                          if (pieceAtNewPosition == '\u0000' && !BlackKingIsCheck(Move(x, y, newX, y, finalOutput))) {
  	                              moves[moveCount][0] = x;
  	                              moves[moveCount][1] = y;
  	                              moves[moveCount][2] = newX;
  	                              moves[moveCount][3] = y;
  	                              moveCount++;
  	                          } else if (Character.isUpperCase(pieceAtNewPosition) && !BlackKingIsCheck(Move(x, y, newX, y, finalOutput))) {
  	                              moves[moveCount][0] = x;
  	                              moves[moveCount][1] = y;
  	                              moves[moveCount][2] = newX;
  	                              moves[moveCount][3] = y;
  	                              moveCount++;
  	                              break;
  	                          } else {
  	                              break;
  	                          }
  	                      }
  	                      
  	                      for (int newX = x - 1; newX >= 0; newX--) {
  	                          char pieceAtNewPosition = chessBoard[newX][y];
  	                          if (pieceAtNewPosition == '\u0000' && !BlackKingIsCheck(Move(x, y, newX, y, finalOutput))) {
  	                              moves[moveCount][0] = x;
  	                              moves[moveCount][1] = y;
  	                              moves[moveCount][2] = newX;
  	                              moves[moveCount][3] = y;
  	                              moveCount++;
  	                          } else if (Character.isUpperCase(pieceAtNewPosition) && !BlackKingIsCheck(Move(x, y, newX, y, finalOutput))) {
  	                              moves[moveCount][0] = x;
  	                              moves[moveCount][1] = y;
  	                              moves[moveCount][2] = newX;
  	                              moves[moveCount][3] = y;
  	                              moveCount++;
  	                              break;
  	                          } else {
  	                              break;
  	                          }
  	                      }
  	                    	
  	                        break;
  	                    case 'h':
  	                    	
    	                        int[] dx = {-1, -2, -2, -1, 1, 2, 2, 1};
    	  	                    int[] dy = {-2, -1, 1, 2, 2, 1, -1, -2};

    	  	                    for (int i = 0; i < 8; i++) {
    	  	                        int newHX = x + dx[i];
    	  	                        int newHY = y + dy[i];

    	  	                        if (newHX >= 0 && newHX < 8 && newHY >= 0 && newHY < 8) {
    	  	                            char pieceAtNewPosition = chessBoard[newHX][newHY];

    	  	                            if (pieceAtNewPosition == '\u0000' || Character.isUpperCase(pieceAtNewPosition)) {
    	  	                            	if(!BlackKingIsCheck(Move(x, y, newHX, newHY, finalOutput))) {
	    	  	                                moves[moveCount][0] = x;
	    	  	                                moves[moveCount][1] = y;
	    	  	                                moves[moveCount][2] = newHX;
	    	  	                                moves[moveCount][3] = newHY;
	    	  	                                moveCount++;
    	  	                            	}
    	  	                            }
    	  	                        }
    	  	                    }
  	                    	
  	                        break;
  	                        
  	                    case 'r':
  	                    	
    	                        int[] drx = {-1, -1, 1, 1};
    	  	                    int[] dry = {-1, 1, 1, -1};

    	  	                    for (int i = 0; i < 4; i++) {
    	  	                        int newRX = x + drx[i];
    	  	                        int newRY = y + dry[i];

    	  	                        while (newRX >= 0 && newRX < 8 && newRY >= 0 && newRY < 8) {
    	  	                            char pieceAtNewPosition = chessBoard[newRX][newRY];

    	  	                            if (pieceAtNewPosition == '\u0000' && !BlackKingIsCheck(Move(x, y, newRX, newRY, finalOutput))) {
    	  	                                moves[moveCount][0] = x;
    	  	                                moves[moveCount][1] = y;
    	  	                                moves[moveCount][2] = newRX;
    	  	                                moves[moveCount][3] = newRY;
    	  	                                moveCount++;
    	  	                            } else if (Character.isUpperCase(pieceAtNewPosition) && !BlackKingIsCheck(Move(x, y, newRX, newRY, finalOutput))) {
    	  	                                moves[moveCount][0] = x;
    	  	                                moves[moveCount][1] = y;
    	  	                                moves[moveCount][2] = newRX;
    	  	                                moves[moveCount][3] = newRY;
    	  	                                moveCount++;
    	  	                                break;
    	  	                            } else {
    	  	                                break;
    	  	                            }

    	  	                            newRX += drx[i];
    	  	                            newRY += dry[i];
    	  	                        }
    	  	                    }
  	                    	
  	                        break;
  	                    case 'q':
  	                    	
    	                        int[] dqx = {-1, -1, 1, 1, -1, 0, 1, 0};
    	  	                    int[] dqy = {-1, 1, 1, -1, 0, 1, 0, -1};

    	  	                    for (int i = 0; i < 8; i++) {
    	  	                        int newQX = x + dqx[i];
    	  	                        int newQY = y + dqy[i];

    	  	                        while (newQX >= 0 && newQX < 8 && newQY >= 0 && newQY < 8) {
    	  	                            char pieceAtNewPosition = chessBoard[newQX][newQY];

    	  	                            if (pieceAtNewPosition == '\u0000' && !BlackKingIsCheck(Move(x, y, newQX, newQY, finalOutput))) {
    	  	                                moves[moveCount][0] = x;
    	  	                                moves[moveCount][1] = y;
    	  	                                moves[moveCount][2] = newQX;
    	  	                                moves[moveCount][3] = newQY;
    	  	                                moveCount++;
    	  	                            } else if (Character.isUpperCase(pieceAtNewPosition) && !BlackKingIsCheck(Move(x, y, newQX, newQY, finalOutput))) {
    	  	                                moves[moveCount][0] = x;
    	  	                                moves[moveCount][1] = y;
    	  	                                moves[moveCount][2] = newQX;
    	  	                                moves[moveCount][3] = newQY;
    	  	                                moveCount++;
    	  	                                break;
    	  	                            } else {
    	  	                                break;
    	  	                            }

    	  	                            newQX += dqx[i];
    	  	                            newQY += dqy[i];
    	  	                        }
    	  	                    }
  	                    	
  	                        break;
  	                    case 'k':
  	                    	
    	                        int[] dkx = {-1, -1, -1, 0, 0, 1, 1, 1};
    	  	                    int[] dky = {-1, 0, 1, -1, 1, -1, 0, 1};

    	  	                    for (int i = 0; i < 8; i++) {
    	  	                        int newKX = x + dkx[i];
    	  	                        int newKY = y + dky[i];

    	  	                        if (newKX >= 0 && newKX < 8 && newKY >= 0 && newKY < 8) {
    	  	                            char pieceAtNewPosition = chessBoard[newKX][newKY];

    	  	                            if (pieceAtNewPosition == '\u0000' || Character.isUpperCase(pieceAtNewPosition)) {
    	  	                            	if(!BlackKingIsCheck(Move(x, y, newKX, newKY, finalOutput))) {
	    	  	                            	moves[moveCount][0] = x;
	    	  	                                moves[moveCount][1] = y;
	    	  	                                moves[moveCount][2] = newKX;
	    	  	                                moves[moveCount][3] = newKY;
	    	  	                                moveCount++;
	    	  	                            }
    	  	                            }
    	  	                        }
    	  	                    }
  	                    	
  	                        break;
  	                        
  	                    default:
  	                        break;
  	                }
  	            }
  	        }
  	    }
  	    
  	    int[][] result = new int[moveCount][4];
  	    System.arraycopy(moves, 0, result, 0, moveCount);
  	    return result;
  	}
  	
  	public String[] FixMove(int startX, int startY, int targetX, int targetY, String[] FinalOutput) {

  		startY = 7 - startY;
  		targetY = 7 - targetY;
  		
  		FinalOutput[(targetY * 8 + targetX)] = FinalOutput[(startY * 8 + startX)];
  		FinalOutput[(startY * 8 + startX)] = "/";
  		
  		return FinalOutput;
  	}
  	
  	public String[] Move(int startX, int startY, int targetX, int targetY, String[] FinalOutput) {
  		
  		startY = 7 - startY;
  		targetY = 7 - targetY;
  		
  	    String[] updatedOutput = Arrays.copyOf(FinalOutput, FinalOutput.length);
  	    
  	    updatedOutput[(targetY * 8 + targetX)] = updatedOutput[(startY * 8 + startX)];
  	    updatedOutput[(startY * 8 + startX)] = "/";
		
  	    return updatedOutput;
  	}
  	
  	public int[][] getWhitePossibleMoves(String[] finalOutput) {
  	    char[][] chessBoard = convertToCharArray(finalOutput);
  	    int[][] moves = new int[64][4];
  	    int moveCount = 0;
  	    
  	    for (int y = 0; y < 8; y++) {
  	        for (int x = 0; x < 8; x++) {
  	            char piece = chessBoard[x][y];

  	            if (Character.isUpperCase(piece)) {
  	                switch (piece) {
  	                
  	              case 'F':
  	                int newfY = y - 1;
  	                int newXLeft = x - 1;
  	                int newXRight = x + 1;

	  	                if (newfY >= 0) {
	  	                    if (chessBoard[x][newfY] == '\u0000') {
	  	                        moves[moveCount][0] = x;
	  	                        moves[moveCount][1] = y;
	  	                        moves[moveCount][2] = x;
	  	                        moves[moveCount][3] = newfY;
	  	                        moveCount++;
	  	                        
	  	                        if (y == 6 && chessBoard[x][y - 2] == '\u0000') {
	  	                            moves[moveCount][0] = x;
	  	                            moves[moveCount][1] = y;
	  	                            moves[moveCount][2] = x;
	  	                            moves[moveCount][3] = y - 2;
	  	                            moveCount++;
	  	                        }
	  	                    }
	  	                    
	  	                    if (newXLeft >= 0 && chessBoard[newXLeft][newfY] != '\u0000' && Character.isLowerCase(chessBoard[newXLeft][newfY])) {
	  	                        moves[moveCount][0] = x;
	  	                        moves[moveCount][1] = y;
	  	                        moves[moveCount][2] = newXLeft;
	  	                        moves[moveCount][3] = newfY;
	  	                        moveCount++;
	  	                    }
	  	                    
	  	                    if (newXRight < 8 && chessBoard[newXRight][newfY] != '\u0000' && Character.isLowerCase(chessBoard[newXRight][newfY])) {
	  	                        moves[moveCount][0] = x;
	  	                        moves[moveCount][1] = y;
	  	                        moves[moveCount][2] = newXRight;
	  	                        moves[moveCount][3] = newfY;
	  	                        moveCount++;
	  	                    }
	  	                }
	
	  	                break;

  	                    case 'T': //T

  	                        for (int newY = y + 1; newY < 8; newY++) {
  	                            char pieceAtNewPosition = chessBoard[x][newY];
  	                            if (pieceAtNewPosition == '\u0000') {
  	                                moves[moveCount][0] = x;
  	                                moves[moveCount][1] = y;
  	                                moves[moveCount][2] = x;
  	                                moves[moveCount][3] = newY;
  	                                moveCount++;
  	                            } else if (Character.isLowerCase(pieceAtNewPosition)) {
  	                                moves[moveCount][0] = x;
  	                                moves[moveCount][1] = y;
  	                                moves[moveCount][2] = x;
  	                                moves[moveCount][3] = newY;
  	                                moveCount++;
  	                                break;
  	                            } else {
  	                                break;
  	                            }
  	                        }

  	                        for (int newY = y - 1; newY >= 0; newY--) {
  	                            char pieceAtNewPosition = chessBoard[x][newY];
  	                            if (pieceAtNewPosition == '\u0000') {
  	                                moves[moveCount][0] = x;
  	                                moves[moveCount][1] = y;
  	                                moves[moveCount][2] = x;
  	                                moves[moveCount][3] = newY;
  	                                moveCount++;
  	                            } else if (Character.isLowerCase(pieceAtNewPosition)) {
  	                                moves[moveCount][0] = x;
  	                                moves[moveCount][1] = y;
  	                                moves[moveCount][2] = x;
  	                                moves[moveCount][3] = newY;
  	                                moveCount++;
  	                                break;
  	                            } else {
  	                                break;
  	                            }
  	                        }

  	                        for (int newX = x + 1; newX < 8; newX++) {
  	                            char pieceAtNewPosition = chessBoard[newX][y];
  	                            if (pieceAtNewPosition == '\u0000') {
  	                                moves[moveCount][0] = x;
  	                                moves[moveCount][1] = y;
  	                                moves[moveCount][2] = newX;
  	                                moves[moveCount][3] = y;
  	                                moveCount++;
  	                            } else if (Character.isLowerCase(pieceAtNewPosition)) {
  	                                moves[moveCount][0] = x;
  	                                moves[moveCount][1] = y;
  	                                moves[moveCount][2] = newX;
  	                                moves[moveCount][3] = y;
  	                                moveCount++;
  	                                break;
  	                            } else {
  	                                break;
  	                            }
  	                        }

  	                        for (int newX = x - 1; newX >= 0; newX--) {
  	                            char pieceAtNewPosition = chessBoard[newX][y];
  	                            if (pieceAtNewPosition == '\u0000') {
  	                                moves[moveCount][0] = x;
  	                                moves[moveCount][1] = y;
  	                                moves[moveCount][2] = newX;
  	                                moves[moveCount][3] = y;
  	                                moveCount++;
  	                            } else if (Character.isLowerCase(pieceAtNewPosition)) {
  	                                moves[moveCount][0] = x;
  	                                moves[moveCount][1] = y;
  	                                moves[moveCount][2] = newX;
  	                                moves[moveCount][3] = y;
  	                                moveCount++;
  	                                break;
  	                            } else {
  	                                break;
  	                            }
  	                        }

  	                        break;

  	                    case 'H':

  	                        int[] dx = {-1, -2, -2, -1, 1, 2, 2, 1};
  	                        int[] dy = {-2, -1, 1, 2, 2, 1, -1, -2};

  	                        for (int i = 0; i < 8; i++) {
  	                            int newHX = x + dx[i];
  	                            int newHY = y + dy[i];

  	                            if (newHX >= 0 && newHX < 8 && newHY >= 0 && newHY < 8) {
  	                                char pieceAtNewPosition = chessBoard[newHX][newHY];

  	                                if (pieceAtNewPosition == '\u0000' || Character.isLowerCase(pieceAtNewPosition)) {
  	                                    moves[moveCount][0] = x;
  	                                    moves[moveCount][1] = y;
  	                                    moves[moveCount][2] = newHX;
  	                                    moves[moveCount][3] = newHY;
  	                                    moveCount++;
  	                                }
  	                            }
  	                        }

  	                        break;

  	                    case 'R':

  	                        int[] drx = {-1, -1, 1, 1};
  	                        int[] dry = {-1, 1, 1, -1};

  	                        for (int i = 0; i < 4; i++) {
  	                            int newRX = x + drx[i];
  	                            int newRY = y + dry[i];

  	                            while (newRX >= 0 && newRX < 8 && newRY >= 0 && newRY < 8) {
  	                                char pieceAtNewPosition = chessBoard[newRX][newRY];

  	                                if (pieceAtNewPosition == '\u0000') {
  	                                    moves[moveCount][0] = x;
  	                                    moves[moveCount][1] = y;
  	                                    moves[moveCount][2] = newRX;
  	                                    moves[moveCount][3] = newRY;
  	                                    moveCount++;
  	                                } else if (Character.isLowerCase(pieceAtNewPosition)) {
  	                                    moves[moveCount][0] = x;
  	                                    moves[moveCount][1] = y;
  	                                    moves[moveCount][2] = newRX;
  	                                    moves[moveCount][3] = newRY;
  	                                    moveCount++;
  	                                    break;
  	                                } else {
  	                                    break;
  	                                }

  	                                newRX += drx[i];
  	                                newRY += dry[i];
  	                            }
  	                        }

  	                        break;

  	                    case 'Q':

  	                        int[] dqx = {-1, -1, 1, 1, -1, 0, 1, 0};
  	                        int[] dqy = {-1, 1, 1, -1, 0, 1, 0, -1};

  	                        for (int i = 0; i < 8; i++) {
  	                            int newQX = x + dqx[i];
  	                            int newQY = y + dqy[i];

  	                            while (newQX >= 0 && newQX < 8 && newQY >= 0 && newQY < 8) {
  	                                char pieceAtNewPosition = chessBoard[newQX][newQY];

  	                                if (pieceAtNewPosition == '\u0000') {
  	                                    moves[moveCount][0] = x;
  	                                    moves[moveCount][1] = y;
  	                                    moves[moveCount][2] = newQX;
  	                                    moves[moveCount][3] = newQY;
  	                                    moveCount++;
  	                                } else if (Character.isLowerCase(pieceAtNewPosition)) {
  	                                    moves[moveCount][0] = x;
  	                                    moves[moveCount][1] = y;
  	                                    moves[moveCount][2] = newQX;
  	                                    moves[moveCount][3] = newQY;
  	                                    moveCount++;
  	                                    break;
  	                                } else {
  	                                    break;
  	                                }

  	                                newQX += dqx[i];
  	                                newQY += dqy[i];
  	                            }
  	                        }

  	                        break;

  	                    case 'K':

  	                        int[] dkx = {-1, -1, -1, 0, 0, 1, 1, 1};
  	                        int[] dky = {-1, 0, 1, -1, 1, -1, 0, 1};

  	                        for (int i = 0; i < 8; i++) {
  	                            int newKX = x + dkx[i];
  	                            int newKY = y + dky[i];

  	                            if (newKX >= 0 && newKX < 8 && newKY >= 0 && newKY < 8) {
  	                                char pieceAtNewPosition = chessBoard[newKX][newKY];

  	                                if (pieceAtNewPosition == '\u0000' || Character.isLowerCase(pieceAtNewPosition)) {
  	                                    moves[moveCount][0] = x;
  	                                    moves[moveCount][1] = y;
  	                                    moves[moveCount][2] = newKX;
  	                                    moves[moveCount][3] = newKY;
  	                                    moveCount++;
  	                                }
  	                            }
  	                        }

  	                        break;
  	                        
  	                    default:
  	                        break;
  	                }
  	            }
  	        }
  	    }
  	    
  	    int[][] result = new int[moveCount][4];
  	    System.arraycopy(moves, 0, result, 0, moveCount);
  	    return result;
  	}
  	
  	public boolean WhiteKingIsCheck(String[] FinalOutput) {
  	    char[][] chessBoard = convertToCharArray(FinalOutput);
  	    int kingX = -1;
  	    int kingY = -1;
  	    
  	    for (int y = 0; y < 8; y++) {
  	        for (int x = 0; x < 8; x++) {
  	            char piece = chessBoard[x][y];
  	            if (piece == 'K') {
  	                kingX = x;
  	                kingY = y;
  	                break;
  	            }
  	        }
  	    }
  	    
  	    int[] dxPawn = {-1, 1};
  	    int[] dyPawn = {-1};
  	    int[] dxKnight = {-1, -2, -2, -1, 1, 2, 2, 1};
  	    int[] dyKnight = {-2, -1, 1, 2, 2, 1, -1, -2};
  	    int[] drx = {-1, 0, 1, 0};
  	    int[] dry = {0, 1, 0, -1};
  	    int[] dqx = {-1, -1, 1, 1, -1, 0, 1, 0};
  	    int[] dqy = {-1, 1, 1, -1, 0, 1, 0, -1};
  	    int[] dx = {-1, -1, 1, 1, -1, 0, 1, 0};
  	    int[] dy = {-1, 1, 1, -1, 0, 1, 0, -1};

  	    for (int i = 0; i < 2; i++) {
  	        int newX = kingX + dxPawn[i];
  	        int newY = kingY + dyPawn[0];

  	        if (newX >= 0 && newX < 8 && newY >= 0 && newY < 8) {
  	            char targetPiece = chessBoard[newX][newY];
  	            if (Character.isLowerCase(targetPiece) && targetPiece == 'f') {
  	                return true;
  	            }
  	        }
  	    }

  	    for (int i = 0; i < 8; i++) {
  	        int newX = kingX + dxKnight[i];
  	        int newY = kingY + dyKnight[i];

  	        if (newX >= 0 && newX < 8 && newY >= 0 && newY < 8) {
  	            char targetPiece = chessBoard[newX][newY];
  	            if (Character.isLowerCase(targetPiece) && targetPiece == 'h') {
  	                return true;
  	            }
  	        }
  	    }

  	    for (int i = 0; i < 4; i++) {
  	        int newX = kingX + drx[i];
  	        int newY = kingY + dry[i];

  	        while (newX >= 0 && newX < 8 && newY >= 0 && newY < 8) {
  	            char targetPiece = chessBoard[newX][newY];
  	            if (targetPiece != '\u0000') {
  	                if (Character.isLowerCase(targetPiece) && (targetPiece == 't' || targetPiece == 'q')) {
  	                    return true;
  	                }
  	                break;
  	            }
  	            newX += drx[i];
  	            newY += dry[i];
  	        }
  	    }

  	    for (int i = 0; i < 4; i++) {
  	        int newX = kingX + dx[i];
  	        int newY = kingY + dy[i];

  	        while (newX >= 0 && newX < 8 && newY >= 0 && newY < 8) {
  	            char targetPiece = chessBoard[newX][newY];
  	            if (targetPiece != '\u0000') {
  	                if (Character.isLowerCase(targetPiece) && (targetPiece == 'r' || targetPiece == 'q')) {
  	                    return true;
  	                }
  	                break;
  	            }
  	            newX += dx[i];
  	            newY += dy[i];
  	        }
  	    }

  	    for (int i = 0; i < 8; i++) {
  	        int newX = kingX + dqx[i];
  	        int newY = kingY + dqy[i];

  	        while (newX >= 0 && newX < 8 && newY >= 0 && newY < 8) {
  	            char targetPiece = chessBoard[newX][newY];
  	            if (targetPiece != '\u0000') {
  	                if (Character.isLowerCase(targetPiece) && targetPiece == 'q') {
  	                    return true;
  	                }
  	                break;
  	            }
  	            newX += dqx[i];
  	            newY += dqy[i];
  	        }
  	    }

  	    int[] dxKing = {-1, -1, -1, 0, 0, 1, 1, 1};
  	    int[] dyKing = {-1, 0, 1, -1, 1, -1, 0, 1};

  	    for (int i = 0; i < 8; i++) {
  	        int newX = kingX + dxKing[i];
  	        int newY = kingY + dyKing[i];

  	        if (newX >= 0 && newX < 8 && newY >= 0 && newY < 8) {
  	            char targetPiece = chessBoard[newX][newY];
  	            if (targetPiece == 'k') {
  	                return true;
  	            }
  	        }
  	    }

  	    return false;
  	}
  	
    public boolean BlackKingIsCheck(String[] FinalOutput) {
        char[][] chessBoard = convertToCharArray(FinalOutput);
        int kingX = -1;
        int kingY = -1;
        
        for (int y = 0; y < 8; y++) {
            for (int x = 0; x < 8; x++) {
                char piece = chessBoard[x][y];
                if (piece == 'k') {
                    kingX = x;
                    kingY = y;
                    break;
                }
            }
        }
        
        int[] dxPawn = {-1, 1};
        int[] dyPawn = {1};
        int[] dxKnight = {-1, -2, -2, -1, 1, 2, 2, 1};
        int[] dyKnight = {-2, -1, 1, 2, 2, 1, -1, -2};
        int[] drx = {-1, 0, 1, 0};
        int[] dry = {0, 1, 0, -1};
        int[] dqx = {-1, -1, 1, 1, -1, 0, 1, 0};
        int[] dqy = {-1, 1, 1, -1, 0, 1, 0, -1};
        int[] dx = {-1, -1, 1, 1, -1, 0, 1, 0};
        int[] dy = {-1, 1, 1, -1, 0, 1, 0, -1};

        for (int i = 0; i < 2; i++) {
            int newX = kingX + dxPawn[i];
            int newY = kingY + dyPawn[0];

            if (newX >= 0 && newX < 8 && newY >= 0 && newY < 8) {
                char targetPiece = chessBoard[newX][newY];
                if (Character.isUpperCase(targetPiece) && targetPiece == 'F') {
                    return true;
                }
            }
        }

        for (int i = 0; i < 8; i++) {
            int newX = kingX + dxKnight[i];
            int newY = kingY + dyKnight[i];

            if (newX >= 0 && newX < 8 && newY >= 0 && newY < 8) {
                char targetPiece = chessBoard[newX][newY];
                if (Character.isUpperCase(targetPiece) && targetPiece == 'H') {
                    return true;
                }
            }
        }

        for (int i = 0; i < 4; i++) {
            int newX = kingX + drx[i];
            int newY = kingY + dry[i];

            while (newX >= 0 && newX < 8 && newY >= 0 && newY < 8) {
                char targetPiece = chessBoard[newX][newY];
                if (targetPiece != '\u0000') {
                    if (Character.isUpperCase(targetPiece) && (targetPiece == 'T' || targetPiece == 'Q')) {
                        return true;
                    }
                    break;
                }
                newX += drx[i];
                newY += dry[i];
            }
        }

        for (int i = 0; i < 4; i++) {
            int newX = kingX + dx[i];
            int newY = kingY + dy[i];

            while (newX >= 0 && newX < 8 && newY >= 0 && newY < 8) {
                char targetPiece = chessBoard[newX][newY];
                if (targetPiece != '\u0000') {
                    if (Character.isUpperCase(targetPiece) && (targetPiece == 'R' || targetPiece == 'Q')) {
                        return true;
                    }
                    break;
                }
                newX += dx[i];
                newY += dy[i];
            }
        }

        for (int i = 0; i < 8; i++) {
            int newX = kingX + dqx[i];
            int newY = kingY + dqy[i];

            while (newX >= 0 && newX < 8 && newY >= 0 && newY < 8) {
                char targetPiece = chessBoard[newX][newY];
                if (targetPiece != '\u0000') {
                    if (Character.isUpperCase(targetPiece) && targetPiece == 'Q') {
                        return true;
                    }
                    break;
                }
                newX += dqx[i];
                newY += dqy[i];
            }
        }
        
        int[] dxKing = {-1, -1, -1, 0, 0, 1, 1, 1};
        int[] dyKing = {-1, 0, 1, -1, 1, -1, 0, 1};

        for (int i = 0; i < 8; i++) {
            int newX = kingX + dxKing[i];
            int newY = kingY + dyKing[i];

            if (newX >= 0 && newX < 8 && newY >= 0 && newY < 8) {
                char targetPiece = chessBoard[newX][newY];
                if (targetPiece == 'K') {
                    return true;
                }
            }
        }

        return false;
    }
  	
  	private char[][] convertToCharArray(String[] finalOutput) {
  	    char[][] chessBoard = new char[8][8];
  	    int index = 0;

  	    for (int y = 7; y >= 0; y--) {
  	        for (int x = 0; x < 8; x++) {
  	            char symbol = finalOutput[index++].charAt(0);

  	            if (symbol != '/') {
  	                chessBoard[x][y] = symbol;
  	            }
  	        }
  	    }

  	    return chessBoard;
  	}
  	
  	private int AnalysePosition(String[] FinalOutput) {
  		
  		//Weiß = großbuchstaben
  		
  	    int[] FieldValues = new int[2];
  	    int i = 0;
  	    
  	    for (String output : FinalOutput) {
  	    	i++;
  	        if (!output.equals("/")) {
  	            char firstChar = output.charAt(0);
  	            int value = 0;
  	            
  	            if (Character.isLowerCase(firstChar)) {
  	                switch (firstChar) {
  	                    case 'f':
  	                        value = FarmerValue;
  	                        break;
  	                    case 'r':
  	                        value = RunnerValue;
  	                        break;
  	                    case 'h':
  	                        value = HorseValue;
  	                        break;
  	                    case 't':
  	                        value = TowerValue;
  	                        break;
  	                    case 'q':
  	                        value = QueenValue;
  	                        break;
  	                    case 'k':
  	                        value = KingValue;
  	                        break;
  	                }
  	            } else {
  	                switch (firstChar) {
  	                    case 'F':
  	                        value = FarmerValue;
  	                        break;
  	                    case 'R':
  	                        value = RunnerValue;
  	                        break;
  	                    case 'H':
  	                        value = HorseValue;
  	                        break;
  	                    case 'T':
  	                        value = TowerValue;
  	                        break;
  	                    case 'Q':
  	                        value = QueenValue;
  	                        break;
  	                    case 'K':
  	                        value = KingValue;
  	                        break;
  	                }
  	            }

  	            if (Character.isUpperCase(firstChar)) {
  	                FieldValues[1] += value;
  	            } else {
  	                FieldValues[0] += value;
  	            }
  	        }
  	    }
  	    
  	    return FieldValues[0] - FieldValues[1];
  	}
  	
  	private void printField(String[] FinalOutput) {
  		
  		for(int i = 0; i < FinalOutput.length; i ++) {
  			String Copy = FinalOutput[i];
  			
  			while(Copy.length()<3) {
  				Copy = Copy + " ";
  			}
  			
  			System.out.print(Copy + " ");
  			
  			if((i+1)%8==0) {
  				System.out.println();
  			}
  		}
  		
		System.out.println();
		
  	}
  	
  	private boolean checkIfFiugureAlive(String FiugreName, String[] FinalOutput) {
  		
  		for(int i = 0; i < FinalOutput.length; i ++) {
  			if(FinalOutput[i].equals(FiugreName)) {
  				return true;
  			}
  		}
  		
  		return false;
  	}
  	
  	private String[] convertToDefaultFormat(String[] FinalOutput) {
  		
  		for(int i = 0; i < FinalOutput.length; i ++) {
  			
  			FinalOutput[i] = FinalOutput[i].replace("T", "WT");
            FinalOutput[i] = FinalOutput[i].replace("H", "WH");
            FinalOutput[i] = FinalOutput[i].replace("R", "WR");
            FinalOutput[i] = FinalOutput[i].replace("Q", "WQ");
            FinalOutput[i] = FinalOutput[i].replace("K", "WK");
            FinalOutput[i] = FinalOutput[i].replace("F", "WF");
  			
            FinalOutput[i] = FinalOutput[i].replace("t", "BT");
            FinalOutput[i] = FinalOutput[i].replace("h", "BH");
            FinalOutput[i] = FinalOutput[i].replace("r", "BR");
            FinalOutput[i] = FinalOutput[i].replace("q", "BQ");
            FinalOutput[i] = FinalOutput[i].replace("k", "BK");
            FinalOutput[i] = FinalOutput[i].replace("f", "BF");
            
  		}
  		
		return FinalOutput;
	}
  	
  	private int possibleMoveAmountForBlack(String[] finalOutput) {
  	    char[][] chessBoard = convertToCharArray(finalOutput);

  	    int moves = 0;

  	    for (int y = 0; y < 8; y++) {
  	        for (int x = 0; x < 8; x++) {
  	            char piece = chessBoard[x][y];
  	            
  	            if (Character.isLowerCase(piece)) {
  	                switch (Character.toLowerCase(piece)) {
  	                    case 'f':
  	                    	
  	                    	int newY = y + 1;
  	                    	int newXLeft = x - 1;
  	                    	int newXRight = x + 1;
  	                    	
  	                    	if (newY < 8 && chessBoard[x][newY] == '\u0000') {
  	                    	    moves++;
  	                    	    
  	                    	    if (y == 1 && chessBoard[x][y + 2] == '\u0000') {
  	                    	        moves++;
  	                    	    }
  	                    	    
  	                    	    if (newXLeft >= 0 && chessBoard[newXLeft][newY] != '\u0000' && Character.isUpperCase(chessBoard[newXLeft][newY])) {
  	                    	        moves++;
  	                    	    }
  	                    	    
  	                    	    if (newXRight < 8 && chessBoard[newXRight][newY] != '\u0000' && Character.isUpperCase(chessBoard[newXRight][newY])) {
  	                    	        moves++;
  	                    	    }
  	                    	}
  	                    	
  	                        break;
  	                    case 't':
  	                    	
    	                      int newTX, newTY;
      	                      
      	                      newTX = x;
      	                      newTY = y + 1;
      	                      while (newTY < 8 && chessBoard[newTX][newTY] == '\u0000') {
      	                          moves++;
      	                          newTY++;
      	                      }
      	                      if (newTY < 8 && Character.isUpperCase(chessBoard[newTX][newTY])) {
      	                          moves++;
      	                      }
      	                      
      	                      newTY = y - 1;
      	                      while (newTY >= 0 && chessBoard[newTX][newTY] == '\u0000') {
      	                          moves++;
      	                          newTY--;
      	                      }
      	                      if (newTY >= 0 && Character.isUpperCase(chessBoard[newTX][newTY])) {
      	                          moves++;
      	                      }
      	                      
      	                      newTY = y;
      	                      
      	                      newTX = x + 1;
      	                      while (newTX < 8 && chessBoard[newTX][newTY] == '\u0000') {
      	                          moves++;
      	                          newTX++;
      	                      }
      	                      if (newTX < 8 && Character.isUpperCase(chessBoard[newTX][newTY])) {
      	                          moves++;
      	                      }
      	                      
      	                      newTX = x - 1;
      	                      while (newTX >= 0 && chessBoard[newTX][newTY] == '\u0000') {
      	                          moves++;
      	                          newTX--;
      	                      }
      	                      if (newTX >= 0 && Character.isUpperCase(chessBoard[newTX][newTY])) {
      	                          moves++;
      	                      }
  	                    	
  	                    	break;
  	                    case 'h':
  	                    	
  	                    	int[] dx = {-1, -2, -2, -1, 1, 2, 2, 1};
	  	                    int[] dy = {-2, -1, 1, 2, 2, 1, -1, -2};

	  	                    for (int i = 0; i < 8; i++) {
	  	                        int newHX = x + dx[i];
	  	                        int newHY = y + dy[i];

	  	                        if (newHX >= 0 && newHX < 8 && newHY >= 0 && newHY < 8) {
	  	                            char pieceAtNewPosition = chessBoard[newHX][newHY];

	  	                            if (pieceAtNewPosition == '\u0000' || Character.isUpperCase(pieceAtNewPosition)) {
	  	                                moves++;
	  	                            }
	  	                        }
	  	                    }
  	                    	
  	                        break;
  	                    case 'r':
  	                    	
  	                       int[] drx = {-1, -1, 1, 1};
   	                       int[] dry = {-1, 1, 1, -1};

   	                       for (int i = 0; i < 4; i++) {
   	                           int newRX = x + drx[i];
   	                           int newRY = y + dry[i];

   	                           while (newRX >= 0 && newRX < 8 && newRY >= 0 && newRY < 8) {
   	                               char pieceAtNewPosition = chessBoard[newRX][newRY];

   	                               if (pieceAtNewPosition == '\u0000') {
   	                                   moves++;
   	                               } else if (Character.isUpperCase(pieceAtNewPosition)) {
   	                                   moves++;
   	                                   break;
   	                               } else {
   	                                   break;
   	                               }

   	                               newRX += drx[i];
   	                               newRY += dry[i];
   	                           }
   	                       }
  	                    	
  	                        break;
  	                    case 'q':
  	                    	
    	                        int[] dqx = {-1, -1, 1, 1, -1, 0, 1, 0};
    	  	                    int[] dqy = {-1, 1, 1, -1, 0, 1, 0, -1};

    	  	                    for (int i = 0; i < 8; i++) {
    	  	                        int newQX = x + dqx[i];
    	  	                        int newQY = y + dqy[i];

    	  	                        while (newQX >= 0 && newQX < 8 && newQY >= 0 && newQY < 8) {
    	  	                            char pieceAtNewPosition = chessBoard[newQX][newQY];

    	  	                            if (pieceAtNewPosition == '\u0000') {
    	  	                                moves++;
    	  	                            } else if (Character.isUpperCase(pieceAtNewPosition)) {
    	  	                                moves++;
    	  	                                break;
    	  	                            } else {
    	  	                                break;
    	  	                            }

    	  	                            newQX += dqx[i];
    	  	                            newQY += dqy[i];
    	  	                        }
    	  	                    }
  	                    	
  	                        break;
  	                    case 'k':
  	                    	
    	                      int[] dkx = {-1, -1, -1, 0, 0, 1, 1, 1};
    	  	                    int[] dky = {-1, 0, 1, -1, 1, -1, 0, 1};

    	  	                    for (int i = 0; i < 8; i++) {
    	  	                        int newKX = x + dkx[i];
    	  	                        int newKY = y + dky[i];

    	  	                        if (newKX >= 0 && newKX < 8 && newKY >= 0 && newKY < 8) {
    	  	                            char pieceAtNewPosition = chessBoard[newKX][newKY];

    	  	                            if (pieceAtNewPosition == '\u0000' || Character.isUpperCase(pieceAtNewPosition)) {
    	  	                                moves++;
    	  	                            }
    	  	                        }
    	  	                    }
  	                    	
  	                        break;
  	                        
  	                    default:
  	                        break;
  	                }
  	            }
  	        }
  	    }

  	    return moves;
  	}
  	
  	private int possibleMoveAmountForWhite(String[] finalOutput) {
  	    char[][] chessBoard = convertToCharArray(finalOutput);

  	    int moves = 0;
  	    
  	    for (int y = 0; y < 8; y++) {
  	        for (int x = 0; x < 8; x++) {
  	            char piece = chessBoard[x][y];
  	            
  	            if (Character.isUpperCase(piece)) {
  	                switch (piece) {
  	                    case 'F':
  	                        int newY = y - 1;
  	                        int newXLeft = x - 1;
  	                        int newXRight = x + 1;

  	                        if (newY >= 0 && chessBoard[x][newY] == '\u0000') {
  	                            moves++;

  	                            if (y == 6 && chessBoard[x][y - 2] == '\u0000') {
  	                                moves++;
  	                            }

  	                            if (newXLeft >= 0 && chessBoard[newXLeft][newY] != '\u0000' && Character.isLowerCase(chessBoard[newXLeft][newY])) {
  	                                moves++;
  	                            }

  	                            if (newXRight < 8 && chessBoard[newXRight][newY] != '\u0000' && Character.isLowerCase(chessBoard[newXRight][newY])) {
  	                                moves++;
  	                            }
  	                        }

  	                        break;
  	                    case 'T':
  	                        int newTX, newTY;

  	                        newTX = x;
  	                        newTY = y - 1;
  	                        while (newTY >= 0 && chessBoard[newTX][newTY] == '\u0000') {
  	                            moves++;
  	                            newTY--;
  	                        }
  	                        if (newTY >= 0 && Character.isLowerCase(chessBoard[newTX][newTY])) {
  	                            moves++;
  	                        }

  	                        newTY = y + 1;
  	                        while (newTY < 8 && chessBoard[newTX][newTY] == '\u0000') {
  	                            moves++;
  	                            newTY++;
  	                        }
  	                        if (newTY < 8 && Character.isLowerCase(chessBoard[newTX][newTY])) {
  	                            moves++;
  	                        }

  	                        newTY = y;

  	                        newTX = x + 1;
  	                        while (newTX < 8 && chessBoard[newTX][newTY] == '\u0000') {
  	                            moves++;
  	                            newTX++;
  	                        }
  	                        if (newTX < 8 && Character.isLowerCase(chessBoard[newTX][newTY])) {
  	                            moves++;
  	                        }

  	                        newTX = x - 1;
  	                        while (newTX >= 0 && chessBoard[newTX][newTY] == '\u0000') {
  	                            moves++;
  	                            newTX--;
  	                        }
  	                        if (newTX >= 0 && Character.isLowerCase(chessBoard[newTX][newTY])) {
  	                            moves++;
  	                        }

  	                        break;
  	                    case 'H':
  	                        int[] dx = {-1, -2, -2, -1, 1, 2, 2, 1};
  	                        int[] dy = {-2, -1, 1, 2, 2, 1, -1, -2};

  	                        for (int i = 0; i < 8; i++) {
  	                            int newHX = x + dx[i];
  	                            int newHY = y + dy[i];

  	                            if (newHX >= 0 && newHX < 8 && newHY >= 0 && newHY < 8) {
  	                                char pieceAtNewPosition = chessBoard[newHX][newHY];

  	                                if (pieceAtNewPosition == '\u0000' || Character.isLowerCase(pieceAtNewPosition)) {
  	                                    moves++;
  	                                }
  	                            }
  	                        }

  	                        break;
  	                    case 'R':
  	                        int[] drx = {-1, -1, 1, 1};
  	                        int[] dry = {-1, 1, 1, -1};

  	                        for (int i = 0; i < 4; i++) {
  	                            int newRX = x + drx[i];
  	                            int newRY = y + dry[i];

  	                            while (newRX >= 0 && newRX < 8 && newRY >= 0 && newRY < 8) {
  	                                char pieceAtNewPosition = chessBoard[newRX][newRY];

  	                                if (pieceAtNewPosition == '\u0000') {
  	                                    moves++;
  	                                } else if (Character.isLowerCase(pieceAtNewPosition)) {
  	                                    moves++;
  	                                    break;
  	                                } else {
  	                                    break;
  	                                }

  	                                newRX += drx[i];
  	                                newRY += dry[i];
  	                            }
  	                        }

  	                        break;
  	                    case 'Q':
  	                        int[] dqx = {-1, -1, 1, 1, -1, 0, 1, 0};
  	                        int[] dqy = {-1, 1, 1, -1, 0, 1, 0, -1};

  	                        for (int i = 0; i < 8; i++) {
  	                            int newQX = x + dqx[i];
  	                            int newQY = y + dqy[i];

  	                            while (newQX >= 0 && newQX < 8 && newQY >= 0 && newQY < 8) {
  	                                char pieceAtNewPosition = chessBoard[newQX][newQY];

  	                                if (pieceAtNewPosition == '\u0000') {
  	                                    moves++;
  	                                } else if (Character.isLowerCase(pieceAtNewPosition)) {
  	                                    moves++;
  	                                    break;
  	                                } else {
  	                                    break;
  	                                }

  	                                newQX += dqx[i];
  	                                newQY += dqy[i];
  	                            }
  	                        }

  	                        break;
  	                    case 'K':
  	                        int[] dkx = {-1, -1, -1, 0, 0, 1, 1, 1};
  	                        int[] dky = {-1, 0, 1, -1, 1, -1, 0, 1};

  	                        for (int i = 0; i < 8; i++) {
  	                            int newKX = x + dkx[i];
  	                            int newKY = y + dky[i];

  	                            if (newKX >= 0 && newKX < 8 && newKY >= 0 && newKY < 8) {
  	                                char pieceAtNewPosition = chessBoard[newKX][newKY];

  	                                if (pieceAtNewPosition == '\u0000' || Character.isLowerCase(pieceAtNewPosition)) {
  	                                    moves++;
  	                                }
  	                            }
  	                        }

  	                        break;
  	                        
  	                    default:
  	                        break;
  	                }
  	            }
  	        }
  	    }

  	    return moves;
  	}
  	
}