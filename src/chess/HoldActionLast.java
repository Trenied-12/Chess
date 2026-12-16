package chess;

import chess.CreateField;

class HoldActionLast implements Runnable {
	
	boolean isButtonPressed = CreateField.isButtonPressed;
	CreateField cf = new CreateField();
	
    @Override
    public void run() {
        while (isButtonPressed) {
            
        	cf.LastButtonAction();
        	
            try {
                Thread.sleep(250);
            	isButtonPressed = CreateField.isButtonPressed;
            } catch (InterruptedException e) {
                e.printStackTrace();
            }
        }
    }
}