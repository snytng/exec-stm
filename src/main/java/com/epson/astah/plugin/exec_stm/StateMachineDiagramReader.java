package com.epson.astah.plugin.exec_stm;

import com.change_vision.jude.api.inf.model.IStateMachine;
import com.change_vision.jude.api.inf.model.IStateMachineDiagram;

public class StateMachineDiagramReader {

	private IStateMachineDiagram diagram = null;
	
	public StateMachineDiagramReader(IStateMachineDiagram diagram){
		this.diagram = diagram;
	}
	
	/**
	 * 状態マシン図に含まれる状態数を取得する
	 * @return 状態数
	 */
	public int getNumberOfStates(){
		IStateMachine statemachine = this.diagram.getStateMachine();
		return statemachine == null ? 0 : statemachine.getVertexes().length;
	}
	
	public int getNumberOfTransitions(){
		IStateMachine statemachine = this.diagram.getStateMachine();
		return statemachine == null ? 0 : statemachine.getTransitions().length;
	}
	
	public static String read(){
		return "<state machine contents>";
	}

}
