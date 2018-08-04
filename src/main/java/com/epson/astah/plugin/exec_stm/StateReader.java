package com.epson.astah.plugin.exec_stm;

import com.change_vision.jude.api.inf.model.IState;
import com.change_vision.jude.api.inf.model.ITransition;

public class StateReader {
	public static String printState(IState iState) {
		String text = "";
		
		String stateName = iState.getName();
		String entryAction = iState.getEntry();
		text += stateName + "の入場アクション：" + entryAction + System.lineSeparator();
		String exitAction = iState.getExit();
		text += stateName + "の退場アクション：" + exitAction + System.lineSeparator();
		String doActivity = iState.getDoActivity();
		text += stateName + "のdoアクティビティ：" + doActivity + System.lineSeparator();
		
		return text;
	}
	
	public static String printTransitions(IState iState){
		String message = "";
		
		for (ITransition iTransition: iState.getOutgoings()) {
			message += TransitionReader.printTransition(iTransition);
		}

		return message;
	}
}
