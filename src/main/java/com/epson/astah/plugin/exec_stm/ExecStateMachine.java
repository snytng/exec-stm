package com.epson.astah.plugin.exec_stm;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.change_vision.jude.api.inf.exception.InvalidUsingException;
import com.change_vision.jude.api.inf.model.IPseudostate;
import com.change_vision.jude.api.inf.model.IState;
import com.change_vision.jude.api.inf.model.IStateMachine;
import com.change_vision.jude.api.inf.model.ITransition;
import com.change_vision.jude.api.inf.model.IVertex;
import com.epson.util.TreeNode;

public class ExecStateMachine {
	
	
	private IStateMachine sm = null;

	private List<IVertex> vertices = null;
	private TreeNode<IVertex> currentVerticies = null; 
	private List<IVertex> currentVertex = null;

	
	private Map<IVertex, IVertex> shallowHistoryPseudostateMap = null;
	private Map<IVertex, IVertex> deepHistoryPseudostateMap = null;
	
	private Map<IVertex, IVertex[][]> multipleRegionVertexMap = null;
	
	private Map<IVertex, IVertex> parentVertex = null;

	private List<ITransition> transitions = null;
	private Map<String, List<IVertex>> transitionVertexMap = null;
	
	public ExecStateMachine(IStateMachine sm){
		this.sm  = sm;
	}

	public void init(){
		// 状態遷移実行のためのデータをリセット
		currentVerticies = new TreeNode<>();
		currentVertex = new ArrayList<>();
		shallowHistoryPseudostateMap = new HashMap<>();
		deepHistoryPseudostateMap = new HashMap<>();

		initStates();
		initRegion();
		initTransitionVertex();
		
		initHistory();
	}
	
	// Verticies
	public List<IVertex> getAllVerticies(){
		if(vertices != null){
			return vertices;
		}

		vertices = new ArrayList<>(); 
		IVertex[] vs = sm.getVertexes();
		System.out.println("@@ getAllVerticies size=" + vs.length);
		
		for(IVertex v : vs){
			System.out.println("@@ getAllVerticies " + v.getName());
			if(v instanceof IState){
				IState s = (IState)v;
				vertices.add(s);
				getAllVerticies(vertices, s);
			}
		}
		
		return vertices;
	}

	private void getAllVerticies(List<IVertex> vertices, IState state){
		IVertex[] vs = state.getSubvertexes();

		if(vs.length == 0){
			return;
		}
		
		System.out.println("@@ getAllVerticies(List) size=" + vs.length);
		for(IVertex v : vs){
			System.out.println("@@ getAllVerticies(List) " + v.getName());
			if(v instanceof IState){
				IState s = (IState)v;
				vertices.add(s);
				getAllVerticies(vertices, s);
			}
		}
	}	

	/**
	 * 領域データベースを作成
	 */
	private void initRegion() {
		multipleRegionVertexMap = new HashMap<>(); 
		parentVertex = new HashMap<>();
		for(IVertex v : getAllVerticies()){
			
			if(v instanceof IState){
				IState s = (IState)v;
				int regionSize = s.getRegionSize();
				IVertex[][] regionVertices = new IVertex[regionSize][];
				try {
					System.out.println("@@ multipleRegionVertex " + v.getName() + "=" + regionVertices.length);
					for(int regionNo = 0; regionNo < regionSize; regionNo++){
						regionVertices[regionNo] = s.getSubvertexes(regionNo);
						System.out.print("@@ multipleRegionVertex " + v.getName() + "-" + regionNo + "=" + regionVertices[regionNo].length);
						System.out.print("->");
						for(IVertex subv : regionVertices[regionNo]){
							System.out.print(subv.getName() + " ");
							parentVertex.put(subv, v);
						}
						System.out.println();
					}
					multipleRegionVertexMap.put(v, regionVertices);
				} catch (InvalidUsingException e) {
					e.printStackTrace();
				}
			}
			
		} // for
		
	}

	public List<IVertex> getAllVerticies(){
		if(vertices != null){
			return vertices;
		}

		vertices = new ArrayList<>(); 
		IVertex[] vs = sm.getVertexes();
		System.out.println("@@ getAllVerticies size=" + vs.length);
		
		for(IVertex v : vs){
			System.out.println("@@ getAllVerticies " + v.getName());
			if(v instanceof IState){
				IState s = (IState)v;
				vertices.add(s);
				getAllVerticies(vertices, s);
			}
		}
		
		return vertices;
	}

	private void getAllVerticies(List<IVertex> vertices, IState state){
		IVertex[] vs = state.getSubvertexes();

		if(vs.length == 0){
			return;
		}
		
		System.out.println("@@ getAllVerticies(List) size=" + vs.length);
		for(IVertex v : vs){
			System.out.println("@@ getAllVerticies(List) " + v.getName());
			if(v instanceof IState){
				IState s = (IState)v;
				vertices.add(s);
				getAllVerticies(vertices, s);
			}
		}
	}	
	
	/**
	 * 遷移データベースを初期化
	 */
	private void initTransitionVertex(){
		transitionVertexMap = new HashMap<>();
		
		for(ITransition t : getAllTransitions()){
			List<IVertex> vs = null;
			String key = t.getName();
			if(transitionVertexMap.keySet().contains(key)){
				vs = transitionVertexMap.get(key);
			} else {
				vs = new ArrayList<>();
			}
			vs.add(t.getSource());
			transitionVertexMap.put(key, vs);
		}
		
		transitionVertexMap.keySet().stream()
		.forEach(key -> {
			System.out.println("@ITransitionVertex=" + key);
			List<IVertex> vs = transitionVertexMap.get(key);
			for(IVertex v : vs){
				System.out.println("\t" + v.getName());
			}
			
		});
	}
	
	private List<ITransition> getAllTransitions(){
		if(transitions != null){
			return transitions;
		}

		transitions = new ArrayList<>(); 
		ITransition[] ts = sm.getTransitions();
		System.out.println("@@ getAllTransitions size=" + ts.length);
		for(ITransition t : ts){
			transitions.add(t);
			System.out.println("@@ getAllTransitions " + t.getName());
		}
		
		return transitions;
	}

	private ITransition getTransition(IVertex v, String transitionName){
		for(ITransition t : v.getOutgoings()){
			if(t.getName().equals(transitionName)){
				return t;
			}
		}
		return null;
	}	

	/**
	 * 履歴状態を初期化
	 */
	private void initHistory(){
		List<IVertex> vs = getAllVerticies();

		System.out.println("@@ initHistory size=" + vs.size());
		for(IVertex sv : vs){
			if(sv instanceof IPseudostate){
				IPseudostate pse = (IPseudostate)sv;

				// Shallow
				if(pse.isShallowHistoryPseudostate()){	
					IState s = (IState)pse.getContainer();
					for(int i = 0; i < s.getRegionSize(); i++){
						try {
							List<IVertex> lvs;
							lvs = Arrays.asList(s.getSubvertexes(i));
							if(lvs.contains(pse)){
								for(IVertex lv : lvs){
									if(lv instanceof IState){
										shallowHistoryPseudostateMap.put(lv, pse);
										System.out.println("@@ shallowHistory: " + lv.getName() + "->" + pse.getName());
									} else if(pse == lv){
										shallowHistoryPseudostateMap.put(pse, null);
										System.out.println("@@ shallowHistoryPseudoState: " + pse.getName());
									}
								}
							}
						} catch (InvalidUsingException e) {
							e.printStackTrace();
						}
					}

				}
				// Deep
				else if(pse.isDeepHistoryPseudostate()){
					IState s = (IState)pse.getContainer();
					for(int i = 0; i < s.getRegionSize(); i++){
						try {
							List<IVertex> lvs;
							lvs = Arrays.asList(s.getSubvertexes(i));
							if(lvs.contains(pse)){
								for(IVertex lv : lvs){
									if(lv instanceof IState){
										deepHistoryPseudostateMap.put(lv, pse);
										System.out.println("@@ deepHistory: " + lv.getName() + "->" + pse.getName());
									} else if(pse == lv){
										deepHistoryPseudostateMap.put(pse, null);
										System.out.println("@@ deepHistoryPseudoState: " + pse.getName());
									}
								}
							}
						} catch (InvalidUsingException e) {
							e.printStackTrace();
						}
					}
				}
			}
		}

	}

	/*
	 * test functions 
	 */
	public IVertex getVertexOf(String name){
		for(IVertex v : getAllVerticies()){
			if(v.getName().equals(name)){
				return v;
			}
		}
		return null;
	}

	public IVertex[][] getRegionVertices(IVertex vertex){
		return multipleRegionVertexMap.get(vertex);
	}

	public IVertex getParentVertex(IVertex v){
		return parentVertex.getOrDefault(v, null);
	}
	
	/*
	/* execution functions
	 */
	
	public boolean isRunning(){
		return (currentVertex != null && currentVertex.isEmpty() == false);
	}

	public void fireEvent(ITransition t){

		return;
	}

	public void updateCurrentState(IVertex v, int index){
		currentVertex = getVertexList(v);

		currentVerticies = getVertexTree(v);
		currentVerticies.printTree();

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
	}

	public List<IVertex> getCurrentStates(){
		return currentVerticies.getAllValues();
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
		List<IVertex> ret = new ArrayList<IVertex>();
		return ret;
	}

	public List<IVertex> getNewTreeState(IVertex v) {
		// TODO Auto-generated method stub
		TreeNode<IVertex> newVertexTree = getVertexTree(v);

		TreeNode<IVertex> cloneVertexTree = currentVerticies.clone();

		//copyVertexTree.replace(newVertexTree);

		return cloneVertexTree.getAllValues();
	}

	public TreeNode<IVertex> getVertexTree(IVertex v) {
		List<IVertex> vertices = getVertexList(v);
		Collections.reverse(vertices);

		TreeNode<IVertex> root = new TreeNode<IVertex>();
		TreeNode<IVertex> tn = root;

		for(IVertex vv : vertices){
			tn = tn.addSubValue(vv);
		}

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
		IVertex[][] subvertices = getRegionVertices(s);
		System.out.println(s.getName() + " has " + subvertices.length + " regions.");
		
		List<IPseudostate> p = new ArrayList<IPseudostate>();
		for(IVertex[] svs : subvertices){
			p.addAll(goIntoState(svs));
		}
		return p;
	}

	//開始疑似状態を取得する
	public List<IPseudostate> goIntoState(IVertex[] svs){
		List<IPseudostate> ret = new ArrayList<IPseudostate>();
		for(IVertex sv : svs){
			//System.out.println(s.getName() + " has " + sv.getName());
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

	public void saveHistoryState() {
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

	public ITransition getTransitionFromVertex(IVertex nv, ITransition t){
		ITransition[] vts = nv.getOutgoings();
		
		for(ITransition vt : vts){
			if(ExecStateMachine.getTransitionName(vt).equals(ExecStateMachine.getTransitionName(t))){
				return vt;
			}
		}
		return null;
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
	
	
	// no_index design
	private List<IVertex> currentStates = new ArrayList<IVertex>();
	private List<IVertex> nextStates = new ArrayList<IVertex>();
	public void initStates(){
		currentStates = new ArrayList<IVertex>();
		nextStates = new ArrayList<IVertex>();
	}

	public void pushState(IVertex v){
		currentStates.add(v);
	}

	public List<IVertex> getStates(){
		return currentStates;
	}

	public void pushNextState(IVertex v){
		nextStates.add(v);
	}
	
	public List<IVertex> getNextStates(){
		return nextStates;
	}
	
	public void goNextStates(){
		currentStates = nextStates;
		nextStates = new ArrayList<IVertex>();
	}

	public boolean areStatesUpdated(){
		// TODO 実装できていない
		//Collections.
		return false;
	}

}
