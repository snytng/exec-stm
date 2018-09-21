package com.epson.astah.plugin.exec_stm;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.change_vision.jude.api.inf.model.IPseudostate;
import com.change_vision.jude.api.inf.model.IState;
import com.change_vision.jude.api.inf.model.IStateMachine;
import com.change_vision.jude.api.inf.model.ITransition;
import com.change_vision.jude.api.inf.model.IVertex;
import com.epson.util.TreeNode;

public class ExecStateMachine {
	private IStateMachine sm = null;
	
	TreeNode<IVertex> currentVerticies = null; 
	List<IVertex> currentVertex = null;
	Map<IVertex, IVertex> shallowHistoryPseudostateMap = null;
	Map<IVertex, IVertex> deepHistoryPseudostateMap = null;

	public ExecStateMachine(IStateMachine sm){
		this.sm  = sm;
	}
	
	public void init(){
		// 状態遷移実行のためのデータをリセット
		currentVerticies = new TreeNode<IVertex>();
		currentVertex = new ArrayList<IVertex>();
		shallowHistoryPseudostateMap = new HashMap<IVertex, IVertex>();
		deepHistoryPseudostateMap = new HashMap<IVertex, IVertex>();
	}
	
	public boolean isRunning(){
		return (currentVertex != null && currentVertex.isEmpty() == false);
	}
	
	public void fireEvent(ITransition t){
		
		return;
	}
	
	public void updateCurrentState(IVertex v, int index){
		currentVertex = getVertexList(v);
		/*
		if(currentVerticies.isEmpty()){
			currentVerticies.add(currentVertex);
		} else {
			currentVerticies.set(index, currentVertex);		
		}
		*/
	}
	
	public List<IVertex> getCurrentState(int index){
		return currentVertex;
		//return currentVerticies.get(index);
	}
	
	public List<IVertex> getVertexList(IVertex v) {
		List<IVertex> verticies = new ArrayList<IVertex>();
		IVertex vv = v;
		do{
			verticies.add(vv);
			//System.out.println("## " + verticies.size() + ":" + "[" + vv.getName() + "]");
			vv = (IVertex)vv.getContainer();
		} while(vv != null);

		return verticies;
	}
	
	public List<IVertex> getCurrentTreeState() {
		// TODO Auto-generated method stub
		List<IVertex> ret = new ArrayList<IVertex>();
		return ret;
	}

	public List<IVertex> getNewTreeState(IVertex v) {
		// TODO Auto-generated method stub
		TreeNode<IVertex> newVertexTree = getVertexTree(v);
		
		TreeNode<IVertex> copyVertexTree = currentVerticies.clone();
		
		//copyVertexTree.replace(newVertexTree);
		
		return copyVertexTree.getAll();
	}
	
	public TreeNode<IVertex> getVertexTree(IVertex v) {
		TreeNode<IVertex> root = new TreeNode<IVertex>();
		
		TreeNode<IVertex> verticies = root;
		IVertex vv = v;
		do{
			verticies = verticies.addSubNode(vv);
			//System.out.println("## " + verticies.size() + ":" + "[" + vv.getName() + "]");
			vv = (IVertex)vv.getContainer();
		} while(vv != null);

		return root;
	}

	
	public void initState(IState s){
		IVertex[] svs = s.getSubvertexes();

		// 履歴疑似状態を含むときに履歴データベースに追加
		for(IVertex sv : svs){
			if(sv instanceof IPseudostate){
				IPseudostate pse = (IPseudostate)sv;
				if(pse.isShallowHistoryPseudostate()){
					System.out.println(s.getName() + " has ShallowHistoryPseudoState");
					if(shallowHistoryPseudostateMap.containsKey(s) == false){
						shallowHistoryPseudostateMap.put(s, null);
					}
				} else if(pse.isDeepHistoryPseudostate()){
					System.out.println(s.getName() + " has DeepHistoryPseudoState");
					if(deepHistoryPseudostateMap.containsKey(s) == false){
						deepHistoryPseudostateMap.put(s, null);
					}
				}
			}
		}
	}
	
	public List<IPseudostate> goIntoState(IState s){
		List<IPseudostate> ret = new ArrayList<IPseudostate>();
		
		IVertex[] svs = s.getSubvertexes();
		//開始疑似状態へ進む
		for(IVertex sv : svs){
			System.out.println(s.getName() + " has " + sv.getName());
			if(sv instanceof IPseudostate){
				IPseudostate pse = (IPseudostate)sv;
				System.out.println(pse.getName() + " is IPseudoState");

				if(pse.isInitialPseudostate() == true){
					System.out.println(pse.getName() + " is InitialPseudoState");
					ret.add(pse);
				}
			}
		}
		
		return ret;
	}

	public void saveHistory() {
		if(currentVertex.size() > 1){
			for(int nvi = 1; nvi < currentVertex.size(); nvi++){
				IVertex nv = currentVertex.get(nvi);
				if(shallowHistoryPseudostateMap.containsKey(nv) == true){
					IVertex addv = currentVertex.get(nvi-1);
					if(addv instanceof IState){
						System.out.println("add shallowHistory " + nv + ":" + addv);
						shallowHistoryPseudostateMap.put(nv, addv);
					}
				} else if(deepHistoryPseudostateMap.containsKey(nv) == true){
					IVertex addv = currentVertex.get(0);
					if(addv instanceof IState){
						System.out.println("add deepHistory " + nv + ":" + addv);
						deepHistoryPseudostateMap.put(nv, addv);
					}
				}
			}
		}
	}
	
	public IVertex getHistoryState(IPseudostate pse){
		IVertex cv = (IVertex)pse.getContainer();
		IVertex hv = null;
		if(cv != null){
			if(pse.isShallowHistoryPseudostate()){
				System.out.println(pse.getName() + " is ShallowHistoryPseudoState");
				hv = shallowHistoryPseudostateMap.get(cv);
			} else if(pse.isDeepHistoryPseudostate()){
				System.out.println(pse.getName() + " is DeepHistoryPseudoState");
				hv = deepHistoryPseudostateMap.get(cv);
			}
		}
		return hv;
	}


	public IPseudostate getInitialPseudoState() {
		IVertex[] vs = sm.getVertexes();
		if(vs.length == 0){
			return null;
		}
		
		for(IVertex v : vs){
			if(v instanceof IPseudostate){
				IPseudostate ps = (IPseudostate)v;
				if(ps.isInitialPseudostate()){
					return ps;
				}
			}
		}

		return null; 
	}

	public boolean hasInitialPseudoState() {
		return (hasInitialPseudoState(sm.getVertexes()) == 1);
	}
	
	public int hasInitialPseudoState(IVertex[] vs) {
		if(vs.length == 0){
			return 0;
		}
		
		for(IVertex v : vs){
			if(v instanceof IPseudostate){
				IPseudostate ps = (IPseudostate)v;
				if(ps.isInitialPseudostate()){
					return 1;
				}
			}
		}

		return -1; 
	}
	
	// transition
	public static  boolean isNullTransition(ITransition t){
		return (t.getGuard().equals("") && t.getEvent().equals(""));
	}

	// name
	public static String getUncaughtTransition(String label){
		return ("    " + "xxxx " + label);
	}

	public static String getVertexName(IVertex v) {
		return "[" + v.getName() + "]";
	}

	public static String getInitialPseudoStateName(IVertex v) {
		return "(EntryPoint:" + v.getName()+ ")";
	}
	
	public static String getTransitionName(ITransition t) {
		String guard = t.getGuard();
		String gstr = guard.equals("") ? "-" : "[" + guard + "]";

		String event = t.getEvent();
		String estr = event.equals("") ? "null" : event;

		return  "    " + "-" + gstr + "-> " + estr;
	}

	public boolean hasTransiton(ITransition t) {
		for(ITransition smt : sm.getTransitions()){
			if(smt.equals(t)){
				return true;
			}
		}
		return false;
	}

	public boolean hasVertex(IVertex v) {
		return hasVertex(v, sm.getVertexes());
	}
	
	private boolean hasVertex(IVertex v, IVertex[] vvs) {
		for(IVertex vv : vvs){
			if(vv.equals(v)){
				return true;
			} else if(vv instanceof IState){
				if(hasVertex(v, ((IState)vv).getSubvertexes())){
					return true;
				}
			}
		}
		return false;
	}

	
	enum IsIn {
		EQUALS,
		SUBSETOF,
		NOTIN
	}
	
	public IsIn isIn(IVertex v){
		if(currentVertex == null || currentVertex.isEmpty()){
			return IsIn.NOTIN;
		}
		
		if(currentVertex.get(0) == v){
			return IsIn.EQUALS;
		}
		else if(currentVertex.contains(v)){
			return IsIn.SUBSETOF;
		} 
		else {
			return IsIn.NOTIN;
		}
	}

}
