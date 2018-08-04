package com.epson.astah.plugin.exec_stm;

import com.change_vision.jude.api.inf.model.IActivityDiagram;
import com.change_vision.jude.api.inf.model.IActivityNode;
import com.change_vision.jude.api.inf.model.IFlow;

public class ActivityDiagramReader {

	private IActivityDiagram diagram = null;

	public ActivityDiagramReader(IActivityDiagram diagram){
		this.diagram = diagram;
	}

	/**
	 * アクティビティ図に含まれるノードの数を取得する
	 * @return ノード数
	 */
	public int getActivityNodes(){
		IActivityNode[] nodes = this.diagram.getActivity().getActivityNodes();
		return nodes == null ? 0 : nodes.length;
	}

	/**
	 * アクティビティ図に含まれるフローの数を取得する
	 * @return フロー数
	 */
	public int getFlows(){
		IFlow[] flows = this.diagram.getActivity().getFlows();
		return flows == null ? 0 : flows.length;
	}


	/**
	 * アクティビティ図をPlantUMLで読み上げる
	 * @return PlantUMLのアクティビティ図文字列
	 */
	public static String read(){
		return "<activity diagrams contents>";
	}

}
