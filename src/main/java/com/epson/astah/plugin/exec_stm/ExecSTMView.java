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

import javax.swing.JButton;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextArea;
import javax.swing.event.ListSelectionEvent;
import javax.swing.event.ListSelectionListener;

import com.change_vision.jude.api.inf.AstahAPI;
import com.change_vision.jude.api.inf.exception.InvalidUsingException;
import com.change_vision.jude.api.inf.model.IComment;
import com.change_vision.jude.api.inf.model.IDiagram;
import com.change_vision.jude.api.inf.model.INamedElement;
import com.change_vision.jude.api.inf.model.IPseudostate;
import com.change_vision.jude.api.inf.model.IState;
import com.change_vision.jude.api.inf.model.ITransition;
import com.change_vision.jude.api.inf.model.IVertex;
import com.change_vision.jude.api.inf.presentation.IPresentation;
import com.change_vision.jude.api.inf.project.ProjectAccessor;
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
IDiagramEditorSelectionListener, 
IEntitySelectionListener
{
	/**
	 * プロパティファイル名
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
		addDiagramListeners();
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
		
		// 内容の初期化
		initPanes(); 
	}

	private void initPanes(){
		stmCommand.setText(VIEW_BUNDLE.getString("Edit.text"));
		textList.setListData(new String[]{VIEW_BUNDLE.getString("Result.text")});
	}
	
	private void addDiagramListeners(){
		diagramViewManager.addDiagramEditorSelectionListener(this);
		diagramViewManager.addEntitySelectionListener(this);	
	}

	// panes
	JTextArea stmCommand = null;
	private Container createTextPane() {
		JScrollPane scrollPane = null;

		stmCommand = new JTextArea(VIEW_BUNDLE.getString("Edit.text"));
		/*
		 * TODO stmCommandを選択するとどこを選択しているかを表示したい
		stmCommand.addCaretListener(new CaretListener() {
			
			@Override
			public void caretUpdate(CaretEvent e) {
				try {
					// 行数を取得する
		            int offset = stmCommand.getCaretPosition();
		            int linecount = stmCommand.getLineOfOffset(offset);
		            int start = stmCommand.getLineStartOffset(linecount);
		            int end = stmCommand.getLineEndOffset(linecount);
					String line = stmCommand.getText(start, end - start).replaceAll("\n", "");
					System.out.println("stmCommand selected text=" + line);
					
					String[] labelId = getLabelAndID(line);
					IPresentation p = getPresentationByID(labelId[1]);
					if(p != null){
						updatePresentationViewEx(p, Color.BLUE);
					}
				} catch (BadLocationException e1) {
					e1.printStackTrace();
				}
			}
		});
		 */

		scrollPane = new JScrollPane(stmCommand);
		return scrollPane;
	}

	static JList<String> textList = null;
	private Container createLabelPane() {
		JScrollPane scrollPane = null;

		textList = new JList<String>(new String[]{VIEW_BUNDLE.getString("Result.text")});
		textList.addListSelectionListener(new ListSelectionListener() {

			@Override
			public void valueChanged(ListSelectionEvent e) {
				if (e.getValueIsAdjusting()) {
					return;
				}

				int index = textList.getSelectedIndex();
				updatePresentationViewEx(execPresentations, index);				
			}
		});

		scrollPane = new JScrollPane(textList);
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

		addButton = new JButton(VIEW_BUNDLE.getString("AddButton.name"));
		addButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				for(IPresentation p: selectedPresentations){
					if(p.getModel() instanceof IComment){
						IComment c = (IComment)p.getModel();
						stmCommand.setText(stmCommand.getText() + "\n" + c.getBody());					
					} else {
						stmCommand.setText(stmCommand.getText() + "\n" + getLabelAndIDString(p));
					}
				}
			}
		});

		execButton = new JButton(VIEW_BUNDLE.getString("ExecButton.name"));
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
					if(isExecutableLine(line) == false){
						continue;
					}

					String[] labelId = getLabelAndID(line);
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

		clearButton = new JButton(VIEW_BUNDLE.getString("ClearButton.name"));
		clearButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				initPanes();
			}
		});

		buttonPanel.add(addButton);
		buttonPanel.add(execButton);
		buttonPanel.add(clearButton);

		return buttonPanel;
	}

	// exec STM functions
	private boolean isExecutableLine(String line){
		// コメント行
		if(line.startsWith("//") == true){
			return false;
		}
		//　ラベルとIDのセパレーターがあるか
		if(getLabelAndID(line).length != 2){
			return false;
		}
		return true;
	}

	private static final String LABELIDSEPARATOR = ":";
	private String getLabelAndIDString(IPresentation p){
		return (p.getLabel() + LABELIDSEPARATOR + p.getID());	
	}
	private String[] getLabelAndID(String labelIDString){
		return labelIDString
				.split(LABELIDSEPARATOR);
	}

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
			updatePresentationViewEx(p, Color.MAGENTA);
		}
	}

	private void updatePresentationViewEx(IPresentation p, Color c){
		// 選択図のビュープロパティーをクリアする
		try {
			diagramViewManager.clearAllViewProperties(selectedDiagram);
		} catch (InvalidUsingException e) {
			e.printStackTrace();
		}

		diagramViewManager.setViewProperty(p, IDiagramViewManager.BACKGROUND_COLOR, c);				
		diagramViewManager.setViewProperty(p, IDiagramViewManager.BORDER_COLOR, c);				
		diagramViewManager.setViewProperty(p, IDiagramViewManager.LINE_COLOR, c);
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

		// 対象のIPresentationを目立たせる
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
	 * 図の選択が変更されたら表示を更新する
	 */
	@Override
	public void diagramSelectionChanged(IDiagramEditorSelectionEvent e) {
		updateDiagramAndEntityView();
	}

	/**
	 * 要素の選択が変更されたら表示を更新する
	 */
	@Override
	public void entitySelectionChanged(IEntitySelectionEvent e) {
		updateDiagramAndEntityView();
	}

	/**
	 * 表示を更新する
	 */
	private void updateDiagramAndEntityView(){
		try {
			// 今選択している図のタイプを取得する
			IDiagram diagram = diagramViewManager.getCurrentDiagram();

			// 選択している図要素のプロパティーを更新する
			updateViewProperties(diagram);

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
}
