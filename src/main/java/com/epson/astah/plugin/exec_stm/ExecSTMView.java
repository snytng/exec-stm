package com.epson.astah.plugin.exec_stm;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.ItemEvent;
import java.awt.event.ItemListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;

import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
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
import com.change_vision.jude.api.inf.model.IFinalState;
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
		add(createOperationPane(), BorderLayout.PAGE_START);

		// 真ん中にテキストとラベル
		JPanel centerPanel = new JPanel();
		centerPanel.setLayout(new GridLayout(1,2));
		centerPanel.add(createTextPane());
		centerPanel.add(createLabelPane());
		add(centerPanel, BorderLayout.CENTER);

		// 内容の初期化
		initExecuteDatabase();
		initAllPane(); 
	}

	private void initAllPane(){
		initCommandPane();
		initResultPane();
	}

	private void initCommandPane(){
		commandTextArea.setText(VIEW_BUNDLE.getString("Edit.text") + "\n");
	}

	private void initResultPane() {
		resultList.setListData(new String[]{VIEW_BUNDLE.getString("Result.text")  + "\n"});
		execLabel.setText(getOKResult(execResults));
		ngResults = execResults;
		ngButton.setText(getNGResult(ngResults));
	}

	private void addDiagramListeners(){
		diagramViewManager.addDiagramEditorSelectionListener(this);
		diagramViewManager.addEntitySelectionListener(this);	
	}

	// panes
	JTextArea commandTextArea = null;
	private Container createTextPane() {
		JScrollPane scrollPane = null;

		commandTextArea = new JTextArea(VIEW_BUNDLE.getString("Edit.text"));
		scrollPane = new JScrollPane(commandTextArea);
		return scrollPane;
	}

	static JList<String> resultList = null;
	private Container createLabelPane() {
		JScrollPane scrollPane = null;

		resultList = new JList<String>(new String[]{VIEW_BUNDLE.getString("Result.text")});
		resultList.addListSelectionListener(new ListSelectionListener() {

			@Override
			public void valueChanged(ListSelectionEvent e) {
				if (e.getValueIsAdjusting()) {
					return;
				}
				
				// カバレッジのときには何もしない
				if(resultPresentations == coveragePresentations){
					return;
				}

				if(resultPresentations.isEmpty()){
					return;
				}

				int index = resultList.getSelectedIndex();
				updatePresentationView(resultPresentations, index);
			}
		});

		scrollPane = new JScrollPane(resultList);
		return scrollPane;
	}

	// basic components
	JButton addButton = null;
	JButton execButton = null;
	JButton clearButton = null;
	// option components
	JButton clearAddExecButton = null;
	JButton addSeparatorButton = null;
	JButton clearExecButton = null;
	JButton execAllButton = null;
	JLabel execLabel = null;
	JButton ngButton = null;
	JButton coverageButton = null;
	// option command 
	JCheckBox detailMenu = null;

	// vertex(state) database
	List<IVertex> nowVertex = null;
	Map<IVertex, IVertex> shallowHistoryPseudostateMap = null;
	Map<IVertex, IVertex> deepHistoryPseudostateMap = null;

	// exec database
	String[] commandStrings = null;
	IPresentation[] diagramPresentations = null;
	int ngButtonIndex = 0;

	// results database
	List<String> execResults = new ArrayList<String>();
	List<IPresentation> execPresentations = new ArrayList<IPresentation>();
	List<String> coverageResults = new ArrayList<String>();
	List<IPresentation> coveragePresentations = new ArrayList<IPresentation>();

	List<String> ngResults = execResults;
	List<IPresentation> resultPresentations = execPresentations;

	private Container createOperationPane() {
		JPanel operationPanel = new JPanel();
		operationPanel.setLayout(new BorderLayout());

		JPanel basicPanel = new JPanel();
		JPanel optionPanel = new JPanel();

		addButton = new JButton(VIEW_BUNDLE.getString("AddButton.name"));
		addButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				addAction();
				execAction();
			}
		});

		execButton = new JButton(VIEW_BUNDLE.getString("ExecButton.name"));
		execButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				execAction();
			}

		});

		clearButton = new JButton(VIEW_BUNDLE.getString("ClearButton.name"));
		clearButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				clearAction();
			}

		});

		clearAddExecButton = new JButton(VIEW_BUNDLE.getString("ClearAddExecButton.name"));
		clearAddExecButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				clearAction();
				addAction();
				execAction();
			}

		});

		addSeparatorButton = new JButton(VIEW_BUNDLE.getString("AddSeparatorButton.name"));
		addSeparatorButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				addSeparatorAction();
			}
		});

		execAllButton = new JButton(VIEW_BUNDLE.getString("ExecAllButton.name"));
		execAllButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				execAllAction();
			}

		});

		clearExecButton = new JButton(VIEW_BUNDLE.getString("ClearExecButton.name"));
		clearExecButton.addActionListener(new ActionListener() {
			@Override
			public void actionPerformed(ActionEvent e) {
				initExecuteDatabase();
				initResultPane();
			}
		});

		execLabel = new JLabel();
		execLabel.setText(getOKResult(execResults));


		ngButton = new JButton();
		ngResults = execResults;
		ngButton.setText(getNGResult(ngResults));
		ngButton.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				List<Integer> ngList = getNGResultList(ngResults);
				if(ngList.isEmpty()){
					return;
				}

				if(ngButtonIndex >= ngList.size()){
					ngButtonIndex = 0;
				}

				int index = ngList.get(ngButtonIndex).intValue();
				resultList.setSelectedIndex(index);
				resultList.ensureIndexIsVisible(index);
				resultList.grabFocus();
				ngButtonIndex++;
			}
		});

		coverageButton = new JButton(VIEW_BUNDLE.getString("CoverageButton.name"));
		coverageButton.addActionListener(new ActionListener() {

			@Override
			public void actionPerformed(ActionEvent e) {
				showInitialPseudoState = true;
				showFinalState = true;
				execAction();
				showInitialPseudoState = false;
				showFinalState = false;

				// 結果を表示
				clearAllViewProperties();	
				coverageResults = new ArrayList<String>();
				coveragePresentations = new ArrayList<IPresentation>();
				try {
					for(IPresentation p: selectedDiagram.getPresentations()){
						if(p.getModel() instanceof IVertex || p.getModel() instanceof ITransition){
							String coverageString = execPresentations.contains(p) ? "<=== OK" : "<=== NG"; 
							coverageResults.add(coverageString + " " + p.getLabel());
							coveragePresentations.add(p);
							if(execPresentations.contains(p)){
								setPresentationView(p, Color.GREEN);								
							} else {
								setPresentationView(p, Color.MAGENTA);
							}
						}
					}
				} catch (InvalidUsingException e1) {
					e1.printStackTrace();
				}
				resultList.setListData(coverageResults.toArray(new String[0]));

				execLabel.setText(getOKResult(coverageResults));
				ngResults = coverageResults;
				ngButton.setText(getNGResult(ngResults));
				resultPresentations = coveragePresentations;
			}
		});

		detailMenu = new JCheckBox(VIEW_BUNDLE.getString("DetailMenu.name"));
		detailMenu.setSelected(false);
		detailMenu.addItemListener(new ItemListener() {

			@Override
			public void itemStateChanged(ItemEvent e) {
				setDetailMenu(detailMenu.isSelected());
			}
		});

		// basic panel
		basicPanel.add(addButton);
		basicPanel.add(new JPanel());
		basicPanel.add(execButton);
		basicPanel.add(new JPanel());
		basicPanel.add(clearButton);

		// option panel
		optionPanel.add(new JPanel());
		optionPanel.add(clearAddExecButton);
		optionPanel.add(addSeparatorButton);
		optionPanel.add(clearExecButton);
		optionPanel.add(execAllButton);
		optionPanel.add(new JPanel());
		optionPanel.add(execLabel);
		optionPanel.add(ngButton);
		optionPanel.add(coverageButton);

		// option panel visible setting
		setDetailMenu(detailMenu.isSelected());

		// operation panel
		operationPanel.add(basicPanel, BorderLayout.LINE_START);
		operationPanel.add(optionPanel, BorderLayout.CENTER);
		operationPanel.add(detailMenu, BorderLayout.LINE_END);

		return operationPanel;
	}

	// menu functions
	private void setDetailMenu(boolean b){
		clearAddExecButton.setVisible(b);
		addSeparatorButton.setVisible(b);
		clearExecButton.setVisible(b);
		execAllButton.setVisible(b);
		execLabel.setVisible(b);
		ngButton.setVisible(b);
		coverageButton.setVisible(b);
	}

	// exec STM functions
	private void addAction() {
		if(selectedPresentations != null){
			for(IPresentation p: selectedPresentations){
				int cpos = commandTextArea.getCaretPosition();
				String stmCommandString = commandTextArea.getText();
				String beforecpos = stmCommandString.substring(0, cpos);
				String aftercpos = stmCommandString.substring(cpos);
				String insertString = null;
				if(p.getModel() instanceof IComment){
					IComment c = (IComment)p.getModel();
					insertString = c.getBody() + "\n";					
				} else if(p.getModel() instanceof ITransition || p.getModel() instanceof IVertex){
					insertString = getCommandString(p) + "\n";
				}
				if(insertString != null){
					commandTextArea.setText(beforecpos + insertString + aftercpos);
				}
			}
		}
	}

	private void execAction() {
		initExecuteDatabase();
		initResultPane();

		prepareCommands();

		if(prepareView()== false){
			return;
		}

		for(String commandString : commandStrings){
			executeCommand(commandString);
		}

		execLabel.setText(getOKResult(execResults));
		ngResults = execResults;
		ngButton.setText(getNGResult(ngResults));
	}

	private void clearAction() {
		initExecuteDatabase();
		initAllPane();
	}

	private void addSeparatorAction() {
		int cpos = commandTextArea.getCaretPosition();
		String stmCommandString = commandTextArea.getText();
		String beforecpos = stmCommandString.substring(0, cpos);
		String aftercpos = stmCommandString.substring(cpos);
		String insertString = COMMAND_EXEC_SEPARATOR + "\n";
		commandTextArea.setText(beforecpos + insertString + aftercpos);
	}

	private void execAllAction() {
		initExecuteResultsDatabase();
		initResultPane();

		try {
			String commandText = "";
			for(IPresentation p: selectedDiagram.getPresentations()){
				if(p.getModel() instanceof IComment){
					IComment c = (IComment)p.getModel();
					commandText += COMMAND_EXEC_SEPARATOR + "\n";
					commandText += c.getBody() + "\n";					
				}
			}
			commandTextArea.setText(commandText);					
		} catch (InvalidUsingException e1) {
			e1.printStackTrace();
			return;
		}

		prepareCommands();

		if(prepareView()== false){
			return;
		}

		for(String commandString : commandStrings){
			executeCommand(commandString);
		}

		execLabel.setText(getOKResult(execResults));
		ngResults = execResults;
		ngButton.setText(getNGResult(ngResults));
	}


	private String getOKResult(List<String> results){
		String okString = "-";
		if(results.size() != 0){
			int ok = 0;
			for(String result : results){
				if(result.contains("<=== OK")){
					ok++;
				}
			}
			okString = Integer.toString(ok);
		}
		return "OK:" + okString;
	}

	private String getNGResult(List<String> results){
		String ngString = "-";
		if(results.size() != 0){
			ngString = Integer.toString(getNGResultList(results).size());
		}
		return (VIEW_BUNDLE.getString("NGButton.name") + ":" + ngString);
	}

	private List<Integer> getNGResultList(List<String> results){
		List<Integer> ngList = new ArrayList<Integer>();
		for(int i = 0; i < results.size(); i++){
			String result = results.get(i);
			if(result.contains("<=== NG")){
				ngList.add(i);
				System.out.println("NG Result=" + result + ":" + i);
			}
		}
		return ngList;

	}

	private void prepareCommands() {
		// コマンド領域から文字列を取得し、行で分割する
		commandStrings = commandTextArea
				.getText()
				.split("\n");
	}

	private boolean prepareView(){
		// 選択している状態マシン図の要素を取得
		diagramPresentations = null;
		try{
			diagramPresentations = selectedDiagram.getPresentations();
		}catch(Exception ex){
			ex.printStackTrace();
		}
		return (diagramPresentations != null);
	}

	private void initExecuteDatabase(){
		initExecuteSTMDatabase();
		initExecuteResultsDatabase();
	}

	private void initExecuteSTMDatabase() {
		// 状態遷移実行のためのデータをリセット
		nowVertex = new ArrayList<IVertex>();
		shallowHistoryPseudostateMap = new HashMap<IVertex, IVertex>();
		deepHistoryPseudostateMap = new HashMap<IVertex, IVertex>();
	}

	private void initExecuteResultsDatabase() {
		// 結果表示のデータをリセット
		execResults = new ArrayList<String>();
		execPresentations = new ArrayList<IPresentation>();

		ngResults = execResults;
		resultPresentations = execPresentations;
	}

	private boolean showLastState = true;
	private static final String COMMAND_EXEC_SEPARATOR = "##########:##########";
	private void executeCommand(String commandString) {
		if(isExecutableCommand(commandString) == false){
			return;
		}

		String[] command = getCommand(commandString);
		String label = command[0];
		String id = command[1];
		System.out.println("command label:id=" + label + ":" + id);

		if(commandString.startsWith(COMMAND_EXEC_SEPARATOR)){
			initExecuteSTMDatabase();
			return;
		}

		boolean isCommandExecuted = false;
		LOOP: for(IPresentation p : diagramPresentations){
			if(p.getLabel().equals(label)){
				System.out.println("The diagram has " + p.getLabel());

				//　もし遷移だったら、
				if(p.getModel() instanceof ITransition){
					ITransition t = (ITransition)p.getModel();

					// 最初に遷移が指定されていたら、遷移元状態を現在の状態に設定する
					if(nowVertex.isEmpty()){
						if(p.getID().equals(id)){
							IVertex v = t.getSource();

							System.out.println(getVertexName(v));
							execResults.add(getVertexName(v));
							execPresentations.add(getPresentation(v));

							nowVertex.add(v);

							isCommandExecuted  = true;							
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

								IVertex v = vt.getTarget();

								System.out.println(getVertexName(v));
								execResults.add(getVertexName(v));
								execPresentations.add(getPresentation(v));

								goNextVertex(v, execResults, p, execPresentations);

								isCommandExecuted  = true;

								break LOOP;
							}
						}
					}

				}
				// もし状態だったら、
				else if(p.getModel() instanceof IVertex){
					IVertex v = (IVertex)p.getModel();
					if(p.getID().equals(id)){

						// 現在の状態がなければ、開始点にする
						if(nowVertex.isEmpty()){
							System.out.println(getVertexName(v));
							execResults.add(getVertexName(v));
							execPresentations.add(getPresentation(v));

							goNextVertex(v, execResults, p, execPresentations);

							isCommandExecuted  = true;
						} 
						// 現在の状態がある場合には、一致結果を表示（IS_IN評価）
						else {
							boolean b = false;
							IVertex v0 = nowVertex.get(0);
							for(IVertex nv : nowVertex){
								if(nv == v){
									if(nv == v0){
										System.out.println("<=== OK. Equals " + getVertexName(v));
										execResults.add("<=== OK. Equals " + getVertexName(v));
										execPresentations.add(getPresentation(v0));

									} else {
										System.out.println("<=== OK. Subset Of " + getVertexName(v));
										execResults.add("<=== OK. Subset Of " + getVertexName(v));
										execPresentations.add(getPresentation(v0));

									}
									b = true;
									break;
								}
							}

							if(b == false){
								System.out.println("<=== NG. Not In " + getVertexName(v));
								execResults.add("<=== NG. Not In " + getVertexName(v));
								execPresentations.add(getPresentation(v0));

							}

							isCommandExecuted  = true;
						} 
						break LOOP;
					}

				}
				// それ以外は何もしない
				else {
					System.out.println("p is not ITransition or IVertex");
				}
			}

		} // LOOP

		// 遷移を記録（状態遷移なし）
		if(isCommandExecuted == false){
			System.out.println(getUncaughtTransition(label));
			execResults.add(getUncaughtTransition(label));
			execPresentations.add(getPresentation(nowVertex.get(0)));
		}

		// 結果を表示
		resultList.setListData(execResults.toArray(new String[0]));
		
		// 最後の状態を表示
		if(showLastState == true){
			int index = execResults.size()-1;
			System.out.println("show last state:index=" + index);
			updatePresentationView(execPresentations, index);
		}
	}

	private boolean isExecutableCommand(String line){
		// コメント行でない
		if(line.startsWith("//") == true){
			return false;
		}
		//　ラベルとIDのセパレーターがある
		if(getCommand(line).length == 2){
			return true;
		}
		return false;
	}

	private static final String COMMANDSEPARATOR = ":";
	private String getCommandString(IPresentation p){
		return (p.getLabel() + COMMANDSEPARATOR + p.getID());	
	}
	private String[] getCommand(String commandString){
		return commandString
				.split(COMMANDSEPARATOR);
	}

	private String getTransitionName(ITransition t) {
		String guard = t.getGuard();
		String gstr = guard.equals("") ? "-" : "[" + guard + "]";

		String event = t.getEvent();
		String estr = event.equals("") ? "null" : event;

		return  "    " + "-" + gstr + "-> " + estr;
	}

	private String getUncaughtTransition(String label){
		return ("    " + "xxxx " + label);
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

	private boolean showPresentationVertexs = true;
	private void updatePresentationView(List<IPresentation> ps, int index) {
		IPresentation p = ps.get(index);

		// 選択図のビュープロパティーをクリアする
		try {
			diagramViewManager.clearAllViewProperties(selectedDiagram);
		} catch (InvalidUsingException e) {
			e.printStackTrace();
		}

		// 対象のIPresentationを目立たせる
		setPresentationView(p, Color.MAGENTA);


		// 状態の親やイベント遷移前の状態を目立たせる
		if(showPresentationVertexs == true){
			// 状態だったら、親を目立たせる
			if(p.getModel() instanceof IVertex){
				IVertex v = (IVertex)p.getModel();
				IPresentation pp = null;
				while((v = (IVertex)v.getContainer()) != null){
					pp = getPresentation(v);
					setPresentationView(pp, Color.PINK);
				}
				// 前状態が履歴状態だったら、目立たせる
				if(index > 0){
					pp = ps.get(index - 1);
					if(pp.getModel() instanceof IPseudostate){
						IPseudostate pse = (IPseudostate)pp.getModel();
						if(pse.isShallowHistoryPseudostate() || pse.isDeepHistoryPseudostate()){
							setPresentationView(pp, Color.GREEN);
						}
					}
				}

			}
			// 遷移だったら、前状態を目立たせる
			else if(p.getModel() instanceof ITransition){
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
					setPresentationView(svp, Color.GREEN);

					while((sv = (IVertex)sv.getContainer()) != null){
						svp = getPresentation(sv);
						setPresentationView(svp, new Color(200,255,200));
					}
				}
			}
		}
	}

	private void clearAllViewProperties(){
		// 選択図のビュープロパティーをクリアする
		try {
			diagramViewManager.clearAllViewProperties(selectedDiagram);
		} catch (InvalidUsingException e) {
			e.printStackTrace();
		}
	}

	private void setPresentationView(IPresentation p, Color c){
		diagramViewManager.setViewProperty(p, IDiagramViewManager.BACKGROUND_COLOR, c);				
		diagramViewManager.setViewProperty(p, IDiagramViewManager.BORDER_COLOR, c);				
		diagramViewManager.setViewProperty(p, IDiagramViewManager.LINE_COLOR, c);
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
	private boolean showFinalState = false;
	private static final int GO_NEXT_VERTEX_LIMIT = 100;
	private void goNextVertex(IVertex v, List<String> execResults, IPresentation p, List<IPresentation> execPresentations) {
		// 状態に入ったら、開始疑似状態、履歴状態、null遷移で進めるところまで進む
		// 同じ状態を繰り返したら終了。
		IVertex previousVertex = null;

		// あるいは無限ループを防止するために上限100回で終了。
		LOOP: for(int i = 0; i < GO_NEXT_VERTEX_LIMIT; i++){
			System.out.println("goNextVertex:" + i + ",v=" + v.getName());

			previousVertex = v;

			// 終了状態だったら、
			if(v instanceof IFinalState){
				IFinalState fs = (IFinalState)v;
				IVertex cv = (IState)fs.getContainer();

				if(cv != null){
					// null遷移
					ITransition[] cvts = cv.getOutgoings();
					System.out.println("cvts size=" + cvts.length);

					for(ITransition cvt : cvts){
						if(isNullTransition(cvt)){
							if(showFinalState == true){
								System.out.println(getVertexName(cv));
								execResults.add(getVertexName(cv));
								execPresentations.add(getPresentation(cv));
							}

							System.out.println(getTransitionName(cvt));
							execResults.add(getTransitionName(cvt));
							execPresentations.add(getPresentation(cvt));

							v = cvt.getTarget();
							System.out.println(getVertexName(v));
							execResults.add(getVertexName(v));
							execPresentations.add(getPresentation(v));

							continue LOOP;
						}
					}
				}

			} else 
				// 通常の状態だったら、
				if(v instanceof IState){
					IState s = (IState)v;
					System.out.println(s.getName() + " is IState");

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

					//開始疑似状態へ進む
					for(IVertex sv : svs){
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
								}

								break;

							}
						}
					}

				}

			// 履歴へ遷移
			if(v instanceof IPseudostate){
				IPseudostate pse = (IPseudostate)v;
				IVertex cv = (IVertex)pse.getContainer();
				IVertex hv = null;
				if(cv != null){
					if(pse.isShallowHistoryPseudostate()){
						System.out.println(pse.getName() + " is ShallowHistoryPseudoState");
						hv = shallowHistoryPseudostateMap.get(cv);
						if(hv != null){
							v = hv;
							System.out.println(getVertexName(v));
							execResults.add(getVertexName(v));
							execPresentations.add(getPresentation(v));
						}
					} else if(pse.isDeepHistoryPseudostate()){
						System.out.println(pse.getName() + " is DeepHistoryPseudoState");
						hv = deepHistoryPseudostateMap.get(cv);
						if(hv != null){
							v = hv;
							System.out.println(getVertexName(v));
							execResults.add(getVertexName(v));
							execPresentations.add(getPresentation(v));
						}
					}
				}
			}

			// null遷移
			ITransition[] nvts = v.getOutgoings();
			System.out.println("nvts size=" + nvts.length);

			// 出力遷移がなければ、親状態のnull遷移を確認する
			IVertex pv = v;
			while(nvts.length == 0){
				pv = (IVertex)pv.getContainer();
				if(pv == null){
					break;
				}
				nvts = pv.getOutgoings();
			}
			
			for(ITransition nvt : nvts){
				if(isNullTransition(nvt)){
					System.out.println(getTransitionName(nvt));
					execResults.add(getTransitionName(nvt));
					execPresentations.add(getPresentation(nvt));

					v = nvt.getTarget();
					System.out.println(getVertexName(v));
					execResults.add(getVertexName(v));
					execPresentations.add(getPresentation(v));

					break;
				}
			}

			// 現在の状態を更新
			nowVertex = new ArrayList<IVertex>();
			IVertex vv = v;
			do{
				nowVertex.add(vv);
				System.out.println(">> " + nowVertex.size() + ":" + "[" + vv.getName() + "]");
				vv = (IVertex)vv.getContainer();
			} while(vv != null);

			// 履歴記録処理
			if(nowVertex.size() > 1){
				for(int nvi = 1; nvi < nowVertex.size(); nvi++){
					IVertex nv = nowVertex.get(nvi);
					if(shallowHistoryPseudostateMap.containsKey(nv) == true){
						IVertex addv = nowVertex.get(nvi-1);
						if(addv instanceof IState){
							System.out.println("add shallowHistory " + nv + ":" + addv);
							shallowHistoryPseudostateMap.put(nv, addv);
						}
					} else if(deepHistoryPseudostateMap.containsKey(nv) == true){
						IVertex addv = nowVertex.get(0);
						if(addv instanceof IState){
							System.out.println("add deepHistory " + nv + ":" + addv);
							deepHistoryPseudostateMap.put(nv, addv);
						}
					}
				}
			}

			// 状態の変化がなければ終了
			if(v == previousVertex){
				break;
			}

		} // for 100 times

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

	@Override
	public void activated() {
	}

	@Override
	public void deactivated() {
	}
}
