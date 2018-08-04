package com.epson.astah.plugin.exec_stm;

import com.change_vision.jude.api.inf.model.IDataFlowDiagram;
import com.change_vision.jude.api.inf.model.IDataFlowNode;

public class DataFlowDiagramReader {

	private IDataFlowDiagram diagram = null;

	public DataFlowDiagramReader(IDataFlowDiagram diagram){
		this.diagram = diagram;
	}

	/**
	 * データフロー図に含まれるデータフローノードの数を取得する
	 * @return データフローノード数
	 */
	public int getDataFlowNodes(){
		IDataFlowNode[] nodes = this.diagram.getDataFlowNodes();
		return nodes == null ? 0 : nodes.length;
	}


}
