package com.epson.astah.plugin.exec_stm;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.StringTokenizer;
import java.util.Vector;

import javax.swing.JButton;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import com.change_vision.jude.api.inf.AstahAPI;
import com.change_vision.jude.api.inf.exception.InvalidUsingException;
import com.change_vision.jude.api.inf.exception.ProjectNotFoundException;
import com.change_vision.jude.api.inf.model.IActivityDiagram;
import com.change_vision.jude.api.inf.model.IClass;
import com.change_vision.jude.api.inf.model.IClassDiagram;
import com.change_vision.jude.api.inf.model.IComment;
import com.change_vision.jude.api.inf.model.ICommunicationDiagram;
import com.change_vision.jude.api.inf.model.IDataFlow;
import com.change_vision.jude.api.inf.model.IDataFlowDiagram;
import com.change_vision.jude.api.inf.model.IDataFlowNode;
import com.change_vision.jude.api.inf.model.IDataStore;
import com.change_vision.jude.api.inf.model.IDiagram;
import com.change_vision.jude.api.inf.model.INamedElement;
import com.change_vision.jude.api.inf.model.IProcessBox;
import com.change_vision.jude.api.inf.model.IPseudostate;
import com.change_vision.jude.api.inf.model.IState;
import com.change_vision.jude.api.inf.model.IStateMachineDiagram;
import com.change_vision.jude.api.inf.model.ITransition;
import com.change_vision.jude.api.inf.model.IVertex;
import com.change_vision.jude.api.inf.presentation.IPresentation;
import com.change_vision.jude.api.inf.project.ProjectAccessor;
import com.change_vision.jude.api.inf.project.ProjectEvent;
import com.change_vision.jude.api.inf.project.ProjectEventListener;
import com.change_vision.jude.api.inf.ui.IPluginExtraTabView;
import com.change_vision.jude.api.inf.ui.ISelectionListener;
import com.change_vision.jude.api.inf.view.IDiagramEditorSelectionEvent;
import com.change_vision.jude.api.inf.view.IDiagramEditorSelectionListener;
import com.change_vision.jude.api.inf.view.IDiagramViewManager;
import com.change_vision.jude.api.inf.view.IEntitySelectionEvent;
import com.change_vision.jude.api.inf.view.IEntitySelectionListener;

public class ExecSTMView 
extends 
JPanel
implements 
IPluginExtraTabView, 
ProjectEventListener, 
IEntitySelectionListener, 
IDiagramEditorSelectionListener, 
ListSelectionListener
{
	/**
	 * プロパティファイルの配置場所
	 */
	private static final String VIEW_PROPERTIES = "com.epson.astah.plugin.exec_stm.view";

	/**
	 * リソースバンドル
	 */
	private static ResourceBundle VIEW_BUNDLE = ResourceBundle.getBundle(VIEW_PROPERTIES, Locale.getDefault());

	private String title = "<Exec STM>";
	private String description = "<This plugin executes STM.>";

	private static final long serialVersionUID = 1L;
	private ProjectAccessor projectAccessor = null;
	private IDiagramViewManager diagramViewManager = null; 

	public ExecSTMView() {
		try {
			projectAccessor = AstahAPI.getAstahAPI().getProjectAccessor();
			diagramViewManager = projectAccessor.getViewManager().getDiagramViewManager();
		} catch (ClassNotFoundException cnfe) {
		} catch (InvalidUsingException iue){
		}

		initProperties();

		initComponents();
	}

	private void initProperties() {
		try {
			title = VIEW_BUNDLE.getString("pluginExtraTabView.title");
			description = VIEW_BUNDLE.getString("pluginExtraTabView.description");
		}catch(Exception e){
			e.printStackTrace();
		}
	}

	private void initComponents() {
		// 一番上はボタンパネル
		setLayout(new BorderLayout());
		add(createButtonPane(), BorderLayout.PAGE_START);

		// 真ん中にテキストとラベル
		JPanel centerPanel = new JPanel();
		centerPanel.setLayout(new GridLayout(1,2));
		centerPanel.add(createTextPane());
		centerPanel.add(createLabelPane());
		add(centerPanel, BorderLayout.CENTER);

		// リスナーへの登録
		addDiagramListeners();
	}

	//
	private void addDiagramListeners(){
		//projectAccessor.addProjectEventListener(this);
		diagramViewManager.addDiagramEditorSelectionListener(this);
		diagramViewManager.addEntitySelectionListener(this);	
	}

	/*
	TODO リストの要素に対応する図要素をフォーカスする
	private void removeDiagaramListeners(){
		//projectAccessor.removeProjectEventListener(this);
		diagramViewManager.removeDiagramEditorSelectionListener(this);
		diagramViewManager.removeEntitySelectionListener(this);	
	}
	 */

	static JList<String> textList = null;
	private Container createLabelPane() {
		JScrollPane scrollPane = null;

		textList = new JList<String>(new String[]{});
		textList.addListSelectionListener(this);

		scrollPane = new JScrollPane(textList);
		return scrollPane;
	}

	JTextArea stmCommand = null;
	private Container createTextPane() {
		JScrollPane scrollPane = null;

		stmCommand = new JTextArea();
		stmCommand.setText("Edit here");

		scrollPane = new JScrollPane(stmCommand);
		return scrollPane;
	}

	// buttons
	JButton addButton = null;
	JButton execButton = null;
	JButton clearButton = null;

	// vertex(state) database
	List<IVertex> nowVertex = null;
	Map<IVertex, IVertex> shallowHistoryPseudostateMap = null;
	Map<IVertex, IVertex> deepHistoryPseudostateMap = null;

	List<String> execResults = new ArrayList<String>();
	List<IPresentation> execPresentations = new ArrayList<IPresentation>();

	private Container createButtonPane() {
		JPanel buttonPanel = new JPanel();

		addButton = new JButton("Add");
		addButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				for(IPresentation p: selectedPresentations){
					if(p instanceof IComment){
						stmCommand.setText(stmCommand.getText() + "\n" + ((IComment)p).getBody());					
					} else {
						stmCommand.setText(stmCommand.getText() + "\n" + p.getLabel() + ":" + p.getID());
					}
				}
			}
		});

		execButton = new JButton("Exec");
		execButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				// コマンド領域から文字列を取得し、行で分割する
				String text = stmCommand.getText();
				String[] labelIds = text.split("\n");

				execResults = new ArrayList<String>();
				execPresentations = new ArrayList<IPresentation>();

				// 今の状態マシン図を取得
				IPresentation[] ps = null;
				try{
					ps = selectedDiagram.getPresentations();
				}catch(Exception ex){
					ex.printStackTrace();
					return;
				}

				// 実行開始
				nowVertex = new ArrayList<IVertex>();
				shallowHistoryPseudostateMap = new HashMap<IVertex, IVertex>();
				deepHistoryPseudostateMap = new HashMap<IVertex, IVertex>();

				for(String line : labelIds){
					if(line.contains(":") == false){
						continue;
					}
					if(line.startsWith("//") == true){
						continue;
					}

					String[] labelId = line.split(":");
					String label = labelId[0];
					String id = labelId[1];
					System.out.println("label:id=" + label + ":" + id);

					LOOP: for(IPresentation p : ps){
						if(p.getLabel().equals(label)){
							System.out.println("p:" + p.getLabel());

							//　遷移だったら、
							if(p.getModel() instanceof ITransition){
								ITransition t = (ITransition)p.getModel();

								// 最初に遷移が指定されていたら、元状態を現在の状態に設定する
								if(nowVertex.size() == 0){
									if(p.getID().equals(id)){
										IVertex v = t.getSource();
										System.out.println(getVertexName(v));
										execResults.add(getVertexName(v));
										execPresentations.add(getPresentation(v));
										updatePresentationView(getPresentation(v));				

										nowVertex.add(v);

									} else {
										continue LOOP;
									}
								}

								// 今の状態から出ていく遷移を検索し、対象の遷移があるかどうかを確認する
								for(IVertex nv : nowVertex){
									ITransition[] vts = nv.getOutgoings();
									for(ITransition vt : vts){
										if(getTransitionName(vt).equals(getTransitionName(t))){

											System.out.println(getTransitionName(vt));
											execResults.add(getTransitionName(vt));
											execPresentations.add(getPresentation(vt));
											updatePresentationView(getPresentation(vt));				

											IVertex v = vt.getTarget();
											System.out.println(getVertexName(v));
											execResults.add(getVertexName(v));
											execPresentations.add(getPresentation(v));
											updatePresentationView(getPresentation(v));				

											goNextVertex(v, execResults, p, execPresentations);

											break LOOP;
										}
									}
								}


							}
							// 状態だったら、
							else if(p.getModel() instanceof IVertex){
								IVertex v = (IVertex)p.getModel();
								if(p.getID().equals(id)){

									// 現在の状態がなければ、開始点にする
									if(nowVertex.size() == 0){
										System.out.println(getVertexName(v));
										execResults.add(getVertexName(v));
										execPresentations.add(getPresentation(v));
										updatePresentationView(getPresentation(v));		

										goNextVertex(v, execResults, p, execPresentations);

									} 
									// 現在の状態がある場合には、一致結果を表示＝IS_IN
									else {
										boolean b = false;
										IVertex v0 = nowVertex.get(0);
										for(IVertex nv : nowVertex){
											if(nv == v){
												if(nv == v0){
													System.out.println("<=== OK. Equals " + getVertexName(v));
													execResults.add("<=== OK. Equals " + getVertexName(v));
													execPresentations.add(getPresentation(v0));
													updatePresentationView(getPresentation(v0));				

												} else {
													System.out.println("<=== OK. Subset Of " + getVertexName(v));
													execResults.add("<=== OK. Subset Of " + getVertexName(v));
													execPresentations.add(getPresentation(v0));
													updatePresentationView(getPresentation(v0));				

												}
												b = true;
												break;
											}
										}

										if(b == false){
											System.out.println("<=== NG. Not In " + getVertexName(v));
											execResults.add("<=== NG. Not In " + getVertexName(v));
											execPresentations.add(getPresentation(v0));
											updatePresentationView(getPresentation(v0));		

										}
									} 
									break LOOP;
								}

							} else {
								System.out.println("p is not ITransition or IVertex");
							}
						}

					}
				}

				textList.setListData(execResults.toArray(new String[0]));
			}

		});

		clearButton = new JButton("Clear");
		clearButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				stmCommand.setText(null);
				textList.setListData(new String[]{});
			}
		});

		buttonPanel.add(addButton);
		buttonPanel.add(execButton);
		buttonPanel.add(clearButton);

		return buttonPanel;
	}

	// exec STM functions
	private String getTransitionName(ITransition t) {
		String guard = t.getGuard();
		String gstr = guard.equals("") ? "-" : "[" + guard + "]";

		String event = t.getEvent();
		String estr = event.equals("") ? "null" : event;

		return  "-" + gstr + "-> " + estr;
	}

	// stm view functions

	private IPresentation getPresentation(INamedElement ne){
		IPresentation ret = null;
		try {
			IPresentation[] ps = selectedDiagram.getPresentations();
			for(IPresentation p : ps){
				if(p.getModel() == ne){
					ret = p;
					break;
				}
			}

		}catch(Exception e){
			e.printStackTrace();
		}
		return ret;
	}

	boolean updateView = false;
	private void updatePresentationView(IPresentation p) {
		if(updateView == true){
			// 選択図のビュープロパティーをクリアする
			try {
				diagramViewManager.clearAllViewProperties(selectedDiagram);
			} catch (InvalidUsingException e) {
				e.printStackTrace();
			}

			diagramViewManager.setViewProperty(p, IDiagramViewManager.BACKGROUND_COLOR, Color.MAGENTA);				
			diagramViewManager.setViewProperty(p, IDiagramViewManager.BORDER_COLOR, Color.MAGENTA);				
			diagramViewManager.setViewProperty(p, IDiagramViewManager.LINE_COLOR, Color.MAGENTA);
		}
	}

	private boolean showPresentationVertexs = true;
	private void updatePresentationViewEx(List<IPresentation> ps, int index) {
		IPresentation p = ps.get(index);

		// 選択図のビュープロパティーをクリアする
		try {
			diagramViewManager.clearAllViewProperties(selectedDiagram);
		} catch (InvalidUsingException e) {
			e.printStackTrace();
		}

		diagramViewManager.setViewProperty(p, IDiagramViewManager.BACKGROUND_COLOR, Color.MAGENTA);				
		diagramViewManager.setViewProperty(p, IDiagramViewManager.BORDER_COLOR, Color.MAGENTA);				
		diagramViewManager.setViewProperty(p, IDiagramViewManager.LINE_COLOR, Color.MAGENTA);

		// 状態の入れ子を表示する
		if(showPresentationVertexs == true){
			if(p.getModel() instanceof IVertex){
				IVertex v = (IVertex)p.getModel();
				IPresentation pp = null;
				while((v = (IVertex)v.getContainer()) != null){
					pp = getPresentation(v);
					diagramViewManager.setViewProperty(pp, IDiagramViewManager.BACKGROUND_COLOR, Color.PINK);				
					diagramViewManager.setViewProperty(pp, IDiagramViewManager.BORDER_COLOR, Color.PINK);				
					diagramViewManager.setViewProperty(pp, IDiagramViewManager.LINE_COLOR, Color.PINK);
				}

			} else if(p.getModel() instanceof ITransition){
				IVertex sv = null;
				IPresentation svp = null;
				for(int i = index - 1; i >= 0; i--){
					svp = ps.get(i);
					if(svp.getModel() instanceof IVertex){
						sv = (IVertex)svp.getModel();
						break;
					}
				}

				if(sv != null){
					svp = getPresentation(sv);
					diagramViewManager.setViewProperty(svp, IDiagramViewManager.BACKGROUND_COLOR, Color.GREEN);				
					diagramViewManager.setViewProperty(svp, IDiagramViewManager.BORDER_COLOR, Color.GREEN);				
					diagramViewManager.setViewProperty(svp, IDiagramViewManager.LINE_COLOR, Color.GREEN);

					while((sv = (IVertex)sv.getContainer()) != null){
						svp = getPresentation(sv);
						diagramViewManager.setViewProperty(svp, IDiagramViewManager.BACKGROUND_COLOR, new Color(200,255,200));				
						diagramViewManager.setViewProperty(svp, IDiagramViewManager.BORDER_COLOR, new Color(200,255,200));				
						diagramViewManager.setViewProperty(svp, IDiagramViewManager.LINE_COLOR, new Color(200,250,200));
					}
				}
			}
		}
	}


	private boolean isNullTransition(ITransition t){
		return (t.getGuard().equals("") && t.getEvent().equals(""));
	}

	private String getVertexName(IVertex v) {
		return "[" + v.getName() + "]";
	}

	private String getInitialPseudoStateName(IVertex v) {
		return "(EntryPoint:" + v.getName()+ ")";
	}

	private boolean showInitialPseudoState = false;
	private void goNextVertex(IVertex v, List<String> execResults, IPresentation p, List<IPresentation> execPresentations) {
		// 状態に入ったら、開始疑似状態やnull遷移で進めるところまで進む 上限100回
		NEXT: for(int i = 0; i < 100; i++){
			//開始疑似状態へ進む
			if(v instanceof IState){
				IState s = (IState)v;
				System.out.println(s.getName() + " is IState");

				IVertex[] svs = s.getSubvertexes();
				LOOP: for(IVertex sv : svs){
					System.out.println(s.getName() + " has " + sv.getName());
					if(sv instanceof IPseudostate){
						IPseudostate pse = (IPseudostate)sv;
						System.out.println(pse.getName() + " is IPseudoState");

						if(pse.isInitialPseudostate() == true){
							System.out.println(pse.getName() + " is InitialPseudoState");
							v = pse;

							if(showInitialPseudoState == true){
								System.out.println(getInitialPseudoStateName(v));
								execResults.add(getInitialPseudoStateName(v));
								execPresentations.add(getPresentation(v));
								updatePresentationView(getPresentation(v));
							}

							break LOOP;

						}
					}
				}
			}

			// null遷移
			ITransition[] nvts = v.getOutgoings();
			System.out.println("nvts size=" + nvts.length);

			for(ITransition nvt : nvts){
				if(isNullTransition(nvt)){
					System.out.println(getTransitionName(nvt));
					execResults.add(getTransitionName(nvt));
					execPresentations.add(getPresentation(nvt));
					updatePresentationView(getPresentation(nvt));				

					v = nvt.getTarget();
					System.out.println(getVertexName(v));
					execResults.add(getVertexName(v));
					execPresentations.add(getPresentation(v));
					updatePresentationView(getPresentation(v));				

					if(v instanceof IPseudostate){
						IPseudostate pse = (IPseudostate)v;
						IVertex cv = (IVertex)pse.getContainer();
						if(cv != null){
							if(pse.isShallowHistoryPseudostate()){
								System.out.println(pse.getName() + " is ShallowHistoryPseudoState");
								if(shallowHistoryPseudostateMap.isEmpty() == true){
									shallowHistoryPseudostateMap.put(cv, pse);
								} else {
									v = shallowHistoryPseudostateMap.get(cv);
									System.out.println(getVertexName(v));
									execResults.add(getVertexName(v));
									execPresentations.add(getPresentation(v));
									updatePresentationView(getPresentation(v));				
								}
							} else if(pse.isDeepHistoryPseudostate()){
								System.out.println(pse.getName() + " is DeepHistoryPseudoState");
								if(deepHistoryPseudostateMap.isEmpty() == true){
									deepHistoryPseudostateMap.put(cv, pse);
								} else {
									v = deepHistoryPseudostateMap.get(cv);
									System.out.println(getVertexName(v));
									execResults.add(getVertexName(v));
									execPresentations.add(getPresentation(v));
									updatePresentationView(getPresentation(v));				
								}
							}
						}
					}

					continue NEXT;
				}
			}
			break;
		}

	// 現在の状態を更新
	nowVertex = new ArrayList<IVertex>();
	do{
		nowVertex.add(v);
		v = (IVertex)v.getContainer();
		if(v != null){
			System.out.println(">>[" + v.getName() + "]");
		}
	} while(v != null);

	// 履歴処理
	if(nowVertex.size() > 1){
		for(int i = 1; i < nowVertex.size(); i++){
			IVertex cv = nowVertex.get(i);
			if(shallowHistoryPseudostateMap.containsKey(cv)){
				shallowHistoryPseudostateMap.put(cv, nowVertex.get(i-1));
			} else if(deepHistoryPseudostateMap.containsKey(cv)){
				deepHistoryPseudostateMap.put(cv, nowVertex.get(0));
			}
		}
	}

	}



	/**
	 * プロジェクトが変更されたら表示を更新する
	 */
	@Override
	public void projectChanged(ProjectEvent e) {
		updateClassView();
	}

	/**
	 * 図の選択が変更されたら表示を更新する
	 */
	@Override
	public void diagramSelectionChanged(IDiagramEditorSelectionEvent e) {
		updateClassView();
	}

	/**
	 * 要素の選択が変更されたら表示を更新する
	 */
	@Override
	public void entitySelectionChanged(IEntitySelectionEvent e) {
		updateClassView();
	}

	/* TODO リストの要素に対応する図要素をフォーカスする
	//private IPresentation selectedPresentation = null;

	/**
	 * 表示を更新する
	 */
	private void updateClassView(){
		try {
			// 今選択している図のタイプを取得する
			IDiagram diagram = diagramViewManager.getCurrentDiagram();

			// 選択している図要素のプロパティーを更新する
			updateViewProperties(diagram);

			// 選択している図を読み上げる
			String message = null;

			// 選択している図がクラス図ならば、クラス図に含まれるクラス数を表示
			if(diagram instanceof IClassDiagram){
				message = getClassDiagramMessage((IClassDiagram)diagram, diagramViewManager);
			}
			// 選択している図がコミュニケーション図ならば、コミュニケーション図の手順を表示
			else if(diagram instanceof ICommunicationDiagram){
				message = getCommunicationDiagramMessage((ICommunicationDiagram)diagram, diagramViewManager);
			}
			// 選択している図が状態マシン図ならば、状態マシン図の手順を表示
			else if(diagram instanceof IStateMachineDiagram){
				message = getStateMachineDiagramMessage((IStateMachineDiagram)diagram, diagramViewManager);
			}
			// 選択している図がアクティビティ図ならば、アクティビティを読み上げ
			else if(diagram instanceof IActivityDiagram){
				message = getActivityDiagramMessage((IActivityDiagram)diagram, diagramViewManager);
			}
			// 選択している図がデータフロー図ならば、プロセスを読み上げ
			else if(diagram instanceof IDataFlowDiagram){
				message = getDataFlowDiagramMessage((IDataFlowDiagram)diagram, diagramViewManager);
			}
			// それ以外はプロジェクトに含まれるクラス数を表示する
			else {
				message = getProjectMessage();
			}

			// メッセージのリスト化
			StringTokenizer st = new StringTokenizer(message, System.lineSeparator());
			int tokens = st.countTokens();
			String[] listData = new String[tokens];
			for(int i = 0; i < tokens; i++){
				listData[i] = st.nextToken();
			}
			textList.setListData(listData);

			// 図の要素を取得
			/* TODO リストの要素に対応する図要素をフォーカスする
			selectedPresentation = null;
			IPresentation[] presentation = diagram.getPresentations();
			if(presentation.length >= 1){
				selectedPresentation = presentation[0];
			}
			 */

		}catch(Exception ex){
			ex.printStackTrace();
		}
	}

	IDiagram selectedDiagram = null;
	IPresentation[] selectedPresentations = null;
	private void updateViewProperties(IDiagram diagram) throws InvalidUsingException {
		// 選択図を保存する
		selectedDiagram = diagram;

		// 選択図のビュープロパティーをクリアする
		try {
			diagramViewManager.clearAllViewProperties(diagram);
			System.out.println("clearAllViewProperties");
		} catch (InvalidUsingException e) {
			e.printStackTrace();
		}

		// 選択要素のビューを設定する
		selectedPresentations = diagramViewManager.getSelectedPresentations();
		for(IPresentation p : selectedPresentations){
			diagramViewManager.setViewProperty(p, IDiagramViewManager.BACKGROUND_COLOR, Color.RED);				
			diagramViewManager.setViewProperty(p, IDiagramViewManager.BORDER_COLOR, Color.RED);				
			diagramViewManager.setViewProperty(p, IDiagramViewManager.LINE_COLOR, Color.RED);				
		}

		System.out.println("setViewProperties");
	}

	private String getProjectMessage(){
		String message = "";
		try {
			message += "このプロジェクトには、" + AstahProjectReader.getNumberOfClasses() + "個のクラスがあります" + System.lineSeparator();
			message += "このプロジェクトには、" + AstahProjectReader.getNumberOfDiagrams() + "個の図があります" + System.lineSeparator();

			// クラスの読み上げ
			Vector<String> classInfoInProject = ClassDiagramReader.readClassDiagramInProject();
			if(classInfoInProject.size() > 0){
				message += "=====" + System.lineSeparator();
				for(String info: classInfoInProject){
					message += info + System.lineSeparator();
				}
			}

		} catch (ProjectNotFoundException e) {
			message = "プロジェクトを開いてください";
		} catch (Exception e) {
			message = "プロジェクトの読み取りに失敗しました";
		}
		return message;
	}

	private String getClassDiagramMessage(IClassDiagram diagram, IDiagramViewManager dvm) {
		String message = "";

		ClassDiagramReader cdr = new ClassDiagramReader(diagram);

		// クラス数の表示
		int noc = cdr.getNumberOfClasses();
		message += "[" + diagram.getName() + "]クラス図には、「" + noc + "個」のクラスがあります" + System.lineSeparator();
		if(noc >= 10){
			message += "※警告: クラス数が10以上です" + System.lineSeparator();
		}

		// 選択要素の表示
		IPresentation[] presentation = dvm.getSelectedPresentations();
		if(presentation.length > 0){
			message += "=====" + System.lineSeparator();
			message += "[" + diagram.getName() + "]クラス図で、" + presentation.length + "個の要素が選択されています" + System.lineSeparator();

			for(int i = 0; i < presentation.length; i++){
				IPresentation p = presentation[i];
				// クラス
				if(p.getModel() instanceof IClass) {
					IClass c = (IClass)p.getModel();
					message += "クラス：「" + c.getName() + "」" + System.lineSeparator();
					message += "クラスの属性：" + ClassReader.printClass(c) + System.lineSeparator();
					// クラスに繋がる関連を読み上げ
					String rels = ClassReader.printRelations(c);
					if(rels != null){
						message += "クラスの関連：" + System.lineSeparator() + rels;
					}
				} 
				// 関連
				else if(RelationReader.isSupportedRelation(p.getModel())) {
					String rel = RelationReader.printRelation(p.getModel());
					if(rel != null){
						message += "関連：" + rel + System.lineSeparator();
					}
				} else {
					message += p.getType() + System.lineSeparator();
				}
			}
		} 
		else {
			// クラス図全体の読み上げ
			Vector<String> classInfoInClassDiagram = cdr.read();
			if(classInfoInClassDiagram.size() > 0){
				message += "=====" + System.lineSeparator();
				for(String info: classInfoInClassDiagram){
					message += info + System.lineSeparator();
				}
			}
		}

		return message;
	}

	private String getCommunicationDiagramMessage(ICommunicationDiagram diagram, IDiagramViewManager dvm) {
		String message = "";

		CommunicationDiagramReader cdr = new CommunicationDiagramReader(diagram);

		// ライフライン数を表示する
		message += "[" + diagram.getName() + "]コミュニケーション図には、";
		message += cdr.getNumberOfLifelines() + "個のライフラインと、";
		message += cdr.getNumberOfMessages() + "個のメッセージがあります";
		message += System.lineSeparator();

		// 選択要素の表示
		IPresentation[] presentation = dvm.getSelectedPresentations();
		if(presentation.length > 0){
			message += "=====" + System.lineSeparator();
			message += "[" + diagram.getName() + "]コミュニケーション図で、" + presentation.length + "個の要素が選択されています" + System.lineSeparator();
		}

		// コミュニケーション手順を表示する
		message += cdr.read();

		return message;
	}

	private String getStateMachineDiagramMessage(IStateMachineDiagram diagram, IDiagramViewManager dvm) {
		String message = "";

		StateMachineDiagramReader smdr = new StateMachineDiagramReader(diagram);

		// ステート数を表示する
		message += "[" + diagram.getName() + "]状態マシン図には、";
		message += smdr.getNumberOfStates() + "個のステートと";
		message += smdr.getNumberOfTransitions() + "個の遷移があります";
		message += System.lineSeparator();

		// 選択要素の表示
		IPresentation[] presentation = dvm.getSelectedPresentations();
		if(presentation.length > 0){
			message += "=====" + System.lineSeparator();
			message += "[" + diagram.getName() + "]状態マシン図で、" + presentation.length + "個の要素が選択されています" + System.lineSeparator();

			for(int i = 0; i < presentation.length; i++){
				IPresentation p = presentation[i];
				// クラス
				if(p.getModel() instanceof IState) {
					IState s = (IState)p.getModel();
					// 状態名の表示
					message += "状態：「" + s.getName() + "」" + System.lineSeparator();

					// 状態の内部属性を表示
					message += StateReader.printState(s) + System.lineSeparator();	

					// 状態から移る遷移を読み上げ
					String tras = StateReader.printTransitions(s);
					if(tras != null){
						message += "遷移：" + System.lineSeparator() + tras; 
					}
				} 
				else if (p.getModel() instanceof ITransition){
					ITransition t = (ITransition)p.getModel();
					String tras = TransitionReader.printTransition(t);
					if(tras != null){
						message += "状態遷移：" + tras + System.lineSeparator();
					}
				}
				else {
					message += p.getType() + System.lineSeparator();
				}
			}
		} else {
			// 状態マシン図にある遷移を読み上げ
			IPresentation[] presentations;
			try {
				presentations = diagram.getPresentations();
				for (IPresentation p : presentations){
					if (p.getModel() instanceof ITransition){
						ITransition t = (ITransition)p.getModel();
						String tras = TransitionReader.printTransition(t);
						if(tras != null){
							message += "状態遷移：" + tras + System.lineSeparator();
						}
					}
				}
			} catch (InvalidUsingException e) {
				e.printStackTrace();
			}
		}

		return message;
	}

	private String getActivityDiagramMessage(IActivityDiagram diagram, IDiagramViewManager dvm) {
		String message = "";

		ActivityDiagramReader adr = new ActivityDiagramReader(diagram);

		// アクティビティ図のノード数を表示する
		message += "[" + diagram.getName() + "]アクティビティ図には、";
		message += adr.getActivityNodes() + "個のノードがあります";
		message += System.lineSeparator();

		return message;
	}

	private String getDataFlowDiagramMessage(IDataFlowDiagram diagram, IDiagramViewManager dvm) {
		String message = "";

		DataFlowDiagramReader dfdr = new DataFlowDiagramReader(diagram);

		// データフロー図のプロセス数を表示する
		message += "[" + diagram.getName() + "]データフロー図には、";
		message += dfdr.getDataFlowNodes() + "個のデータフローノードがあります";
		message += System.lineSeparator();

		// 選択要素の表示
		IPresentation[] presentation = dvm.getSelectedPresentations();
		if(presentation.length > 0){
			message += "=====" + System.lineSeparator();
			message += "[" + diagram.getName() + "]データフロー図で、" + presentation.length + "個の要素が選択されています" + System.lineSeparator();

			for(int i = 0; i < presentation.length; i++){
				IPresentation p = presentation[i];
				// プロセス図
				if(p.getModel() instanceof IProcessBox) {
					IProcessBox pb = (IProcessBox)p.getModel();
					// ノード名の表示
					message += "ノード：「" + pb.getName() + "」" + System.lineSeparator();

					// プロセスの入力の読み上げ
					IDataFlow[] inFlows = pb.getIncomings();
					for(IDataFlow inf : inFlows){
						IDataFlowNode source = inf.getSource();
						if(source instanceof IDataStore){
							IDataStore ds = (IDataStore)source;
							message += ds.getName();
							String infName = inf.getName();
							System.out.println("infName=" + infName);
							if(infName != null && infName.startsWith("[") == true){
								infName = infName.substring(1, infName.length()-1);
							}
							if(infName.equals("") == false ){
								message += "の" + infName;
							}
							message += "、";
						}
					}

					// プロセス
					message += "を用いて、" + pb.getName() + "ことで、";

					// プロセスの出力の読み上げ
					IDataFlow[] outFlows = pb.getOutgoings();
					for(IDataFlow outf : outFlows){
						IDataFlowNode target = outf.getTarget();
						if(target instanceof IDataStore){
							IDataStore ds = (IDataStore)target;
							String outfName = outf.getName();
							System.out.println("outfName=" + outfName);
							if(outfName != null && outfName.startsWith("[") == true){
								outfName = outfName.substring(1, outfName.length()-1);
							}
							if(outfName.equals("") == false ){
								message += outfName + "が入った";
							}
							message += ds.getName() + "、";
						}
					}
					message += "を作りだす。" + System.lineSeparator();
				}
				else {
					message += p.getType() + System.lineSeparator();
				}
			}


		}

		return message;
	}

	// ProjectListener
	@Override
	public void projectClosed(ProjectEvent e) {
	}

	@Override
	public void projectOpened(ProjectEvent e) {
	}

	// IPluginExtraTabView
	@Override
	public void addSelectionListener(ISelectionListener listener) {
	}

	@Override
	public Component getComponent() {
		return this;
	}

	@Override
	public String getDescription() {
		return description;
	}

	@Override
	public String getTitle() {
		return title;
	}

	public void activated() {
	}

	public void deactivated() {
	}

	// ListSelectionListener
	@Override
	public void valueChanged(ListSelectionEvent e) {
		if (e.getValueIsAdjusting()) {
			return;
		}

		int index = textList.getSelectedIndex();

		IPresentation p = execPresentations.get(index);
		//updatePresentationView(p);		
		updatePresentationViewEx(execPresentations, index);				
	}

}
