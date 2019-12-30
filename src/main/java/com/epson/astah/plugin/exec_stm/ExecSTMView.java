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
import java.util.List;
import java.util.Locale;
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
import com.change_vision.jude.api.inf.model.INamedElement;
import com.change_vision.jude.api.inf.model.IPseudostate;
import com.change_vision.jude.api.inf.model.IState;
import com.change_vision.jude.api.inf.model.IStateMachineDiagram;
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
		//initExecuteDatabase();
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
	ExecStateMachine esm = null;

	// exec database
	String[] commandStrings = null;
	IPresentation[] diagramPresentations = null;
	int ngButtonIndex = 0;

	// results database
	List<String> execResults = new ArrayList<String>();
	List<IPresentation> execPresentations = new ArrayList<IPresentation>();
	List<String> coverageResults = new ArrayList<String>();
	List<IPresentation> coveragePresentations = new ArrayList<IPresentation>();
	List<String> actionResults = new ArrayList<String>();
	List<IPresentation> actionPresentations = new ArrayList<IPresentation>();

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
				execAction();
				showInitialPseudoState = false;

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

		showAction = b;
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

		int commandCount = 0;
		for(String commandString : commandStrings){
			if(isExecutableCommand(commandString)){
				commandCount++;
			}
		}
		if(commandCount == 0){
			// 選択している状態遷移の疑似開始状態に設定する
			if(esm.hasInitialPseudoState()){
				IPresentation p = getPresentation(esm.getInitialPseudoState());
				commandStrings = new String[]{getCommandString(p)};
			}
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
		clearAllViewProperties();

		checkAction();
	}

	private void checkAction() {
		initExecuteDatabase();
		initResultPane();

		if(prepareView()== false){
			return;
		}

		// 選択している状態遷移の疑似開始状態に設定する
		IStateMachineDiagram std =(IStateMachineDiagram)selectedDiagram; 
		IVertex[] smvs = std.getStateMachine().getVertexes();
		checkInitialPseudosate(smvs, null);

		// 結果を表示
		resultList.setListData(execResults.toArray(new String[0]));

		execLabel.setText(getOKResult(execResults));
		ngResults = execResults;
		ngButton.setText(getNGResult(ngResults));
	}

	private void checkInitialPseudosate(IVertex[] vs, IState s){
		boolean hasInitialPseudoState = false;

		if(vs.length == 0){
			hasInitialPseudoState = true;
		}

		for(IVertex v : vs){
			if(v instanceof IPseudostate){
				IPseudostate ps = (IPseudostate)v;
				if(ps.isInitialPseudostate()){
					System.out.println("<=== OK." + ExecStateMachine.getVertexName(v));
					execResults.add("<=== OK." + ExecStateMachine.getVertexName(v));
					execPresentations.add(getPresentation(ps));
					hasInitialPseudoState = true;
					break;
				}
			}
		}
		if(hasInitialPseudoState == false){
			System.out.println("<=== NG." + (s != null ? ExecStateMachine.getVertexName(s) : "(Root)"));
			execResults.add("<=== NG." + (s != null ? ExecStateMachine.getVertexName(s) : "(Root)"));
			execPresentations.add((s != null ? getPresentation(s) : null));
		}

		for(IVertex v : vs){
			if(v instanceof IState){
				IState sv = (IState)v;
				for(int i = 0; i < sv.getRegionSize(); i++){
					IVertex[] svs;
					try {
						svs = sv.getSubvertexes(i);
						checkInitialPseudosate(svs, sv);
					} catch (InvalidUsingException e) {
						e.printStackTrace();
					}
				}

			}
		}
	}

	//option exec STM function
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
		commandStrings = 
				commandTextArea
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
		initExecuteStateMachine();
		initExecuteResultsDatabase();
	}

	private void initExecuteStateMachine() {
		esm.init();
	}

	private void initExecuteResultsDatabase() {
		// 結果表示のデータをリセット
		execResults = new ArrayList<String>();
		execPresentations = new ArrayList<IPresentation>();

		ngResults = execResults;
		resultPresentations = execPresentations;
	}

	private boolean updateViewOfLastState = true;
	private void executeCommand(String commandString) {
		if(isExecutableCommand(commandString) == false){
			return;
		}

		String[] command = getCommand(commandString);
		String label = command[0];
		String id    = command[1];
		System.out.println("@@ command label:id=" + label + ":" + id);

		if(isResetCommand(commandString)){
			initExecuteStateMachine();
			return;
		}

		IPresentation commandp = getPresentation(id);

		boolean isCommandExecuted = false;
		boolean startsWithPseudoInitialState = false;

		// もし遷移だったら、
		if(isCommandTransition(commandp)){
			ITransition t = (ITransition)commandp.getModel();

			//esm.transit(t);

			if(esm.hasTransiton(t)){
				System.out.println("@@ The diagram has the Transition:" + commandp.getLabel());

				// 実行中でない＝現在の状態がない場合には、初期状態を設定する
				if(esm.isRunning() == false){
					IVertex v = null;

					// 選択している状態遷移の疑似開始状態に設定する
					if(esm.hasInitialPseudoState()){
						v = esm.getInitialPseudoState();
					}

					// 遷移の元状態を現在の状態に設定する
					if(startsWithPseudoInitialState == false){
						v = t.getSource();
					}

					// 最初の状態が設定できたら実行
					if(v != null){
						esm.pushState(v);
						goNext(t);
						isCommandExecuted  = true;
					}
				}

				// 今の状態から出ていく遷移を検索し、対象の遷移があるかどうかを確認する
				int index = 0;					
				for(IVertex nv : esm.getCurrentStates()){

					ITransition vt = esm.getTransitionFromVertex(nv, t);

					if(vt != null){

						IVertex v = vt.getTarget();

						goTransition(vt, v, index);

						goNextVertex(v, vt, index);

						isCommandExecuted  = true;

						break;
					}
				}
			}

		}
		// もし状態だったら、
		else if(isCommandVertex(commandp)){
			IVertex v = (IVertex)commandp.getModel();

			if(esm.hasVertex(v)){

				System.out.println("@@ The diagram has the Vertex:" + commandp.getLabel());

				// 現在の状態がなければ、開始状態を設定する
				if(esm.isRunning() == false){

					IVertex sv = null;

					// 選択している状態遷移の疑似開始状態に設定する
					if(esm.hasInitialPseudoState()){
						sv = esm.getInitialPseudoState();
					}

					// 遷移の元状態を現在の状態に設定する
					if(startsWithPseudoInitialState == false){
						sv = v;
					}

					// 最初の状態が設定できたら実行
					if(sv != null){
						int index = 0;
						goNextVertex(sv, null, index);
						isCommandExecuted  = true;
					}
				} 
				else {
					// 指定の状態との一致結果を表示（IS_IN評価）
					switch(esm.isIn(v)){
					case EQUALS:
						System.out.println("<=== OK. Equals " + ExecStateMachine.getVertexName(v));
						execResults.add("<=== OK. Equals " + ExecStateMachine.getVertexName(v));
						execPresentations.add(getPresentation(v));
						break;

					case SUBSETOF:
						System.out.println("<=== OK. Subset Of " + ExecStateMachine.getVertexName(v));
						execResults.add("<=== OK. Subset Of " + ExecStateMachine.getVertexName(v));
						execPresentations.add(getPresentation(v));
						break;

					case NOTIN:
						System.out.println("<=== NG. Not In " + ExecStateMachine.getVertexName(v));
						execResults.add("<=== NG. Not In " + ExecStateMachine.getVertexName(v));
						execPresentations.add(getPresentation(v));
						break;

					default:
						System.out.println("$$ Error " + ExecStateMachine.getVertexName(v));
						break;
					}
					isCommandExecuted  = true;
				}
			}
		}
		// それ以外のモデルでは何もしない
		else {
			System.out.println("$$ Error: p is not ITransition or IVertex");
		}

		// 遷移が実行されなかったことを記録
		if(isCommandExecuted == false){
			System.out.println(ExecStateMachine.getUncaughtTransition(label));
			execResults.add(ExecStateMachine.getUncaughtTransition(label));
			execPresentations.add(getPresentation(esm.getCurrentState(0).get(0)));
		}

		// 実行結果をリストへ表示
		resultList.setListData(execResults.toArray(new String[0]));

		// 最後の状態を図上で強調表示
		if(updateViewOfLastState){
			int index = execResults.size()-1;
			System.out.println("show last state:index=" + index);
			updatePresentationView(execPresentations, index);
		}
	}

	private boolean isCommandTransition(IPresentation commandp){
		return (commandp != null && commandp.getModel() instanceof ITransition);
	}

	private boolean isCommandVertex(IPresentation commandp){
		return (commandp != null && commandp.getModel() instanceof IVertex);
	}

	private static final String COMMAND_EXEC_SEPARATOR = "##########:##########";
	private boolean isResetCommand(String command){
		return command.startsWith(COMMAND_EXEC_SEPARATOR);
	}

	private void goTransition(ITransition vt, IVertex v, int index) {
		// 遷移の記録
		System.out.println(ExecStateMachine.getTransitionName(vt));
		execResults.add(ExecStateMachine.getTransitionName(vt));
		execPresentations.add(getPresentation(vt));

		// 今までの状態から退場アクションを記録
		saveExitActions(esm.getCurrentState(index), esm.getVertexList(v), vt); 

		// 遷移アクションを記録
		saveTransitionAction(vt);
	}

	private void goTransition(ITransition vt, IVertex v) {
		// 遷移の記録
		System.out.println(ExecStateMachine.getTransitionName(vt));
		execResults.add(ExecStateMachine.getTransitionName(vt));
		execPresentations.add(getPresentation(vt));

		// 今までの状態から退場アクションを記録
		// TODO
		//saveExitActions(esm.getCurrentState(index), esm.getVertexList(v), vt); 

		// 遷移アクションを記録
		// TODO
		//saveTransitionAction(vt);
	}


	
	private void saveEntryActions(final List<IVertex> from, final List<IVertex> to, ITransition t){
		java.util.Collections.reverse(to);
		for(IVertex tov : to){
			if(from.contains(tov) == false){
				saveEntryAction(tov, t);
			}
		}
	}

	private void saveExitActions(final List<IVertex> from, final List<IVertex> to, ITransition t){
		for(IVertex fromv : from){
			if(to.contains(fromv) == false){
				saveExitAction(fromv, t);
			}
		}
	}

	private boolean showInitialPseudoState = true;
	private static final int GO_NEXT_VERTEX_LIMIT = 100;
	private void goNextVertex(IVertex v, ITransition t, int index) {
		// 状態に入ったら、開始疑似状態、履歴状態、null遷移で進めるところまで進む
		// 同じ状態を繰り返したら終了。
		IVertex previousVertex = null;

		// あるいは無限ループを防止するために上限回(GO_NEXT_VERTEX_LIMIT)で終了。
		for(int i = 0; i < GO_NEXT_VERTEX_LIMIT; i++){
			System.out.println("goNextVertex:" + i + ",v=" + v.getName());

			previousVertex = v;

			// 疑似状態だったら、
			if(v instanceof IPseudostate){
				System.out.println(v.getName() + " is IPseudoState");

				// 新しい状態への入場アクションを記録
				if(esm.isRunning()){
					saveEntryActions(esm.getCurrentState(index), esm.getVertexList(v), t);
					//saveEntryActions(esm.getCurrentTreeState(), esm.getNewTreeState(v), t);
				}

				// 状態の記録
				System.out.println(ExecStateMachine.getVertexName(v));
				execResults.add(ExecStateMachine.getVertexName(v));
				execPresentations.add(getPresentation(v));

				// 現在の状態を更新
				esm.updateCurrentState(v, index);

				// 履歴を記憶
				esm.saveHistoryState();			

			} 
			// 通常の状態だったら、
			else if(v instanceof IState){
				IState s = (IState)v;
				System.out.println(s.getName() + " is IState");

				// 新しい状態への入場アクションを記録
				saveEntryActions(esm.getCurrentState(0), esm.getVertexList(v), t);

				// 状態の記録
				System.out.println(ExecStateMachine.getVertexName(v));
				execResults.add(ExecStateMachine.getVertexName(v));
				execPresentations.add(getPresentation(v));

				// 現在の状態を更新
				esm.updateCurrentState(v, index);

				// 履歴を記憶
				esm.saveHistoryState();			

				// 状態の初期化
				esm.initState(s);

				// 状態に含まれる領域ごとの疑似開始状態へ進む
				List<IPseudostate> pss = esm.goIntoState(s);
				System.out.println(s.getName() + " has " + pss.size() + " pseudostate(s).");
				for(IVertex ps : pss){
					v = ps;

					if(showInitialPseudoState){
						System.out.println(ExecStateMachine.getInitialPseudoStateName(v));
						execResults.add(ExecStateMachine.getInitialPseudoStateName(v));
						execPresentations.add(getPresentation(v));
					}
				}
			}

			// 履歴状態だったら、履歴へ遷移
			if(v instanceof IPseudostate){
				IVertex hv = esm.getHistoryState((IPseudostate)v);
				if(hv != null){
					v = hv;
					System.out.println(ExecStateMachine.getVertexName(v));
					execResults.add(ExecStateMachine.getVertexName(v));
					execPresentations.add(getPresentation(v));
				}
			}

			// 新しい状態への入場アクションを記録
			saveEntryActions(esm.getCurrentState(index), esm.getVertexList(v), null);

			// 現在の状態を更新
			esm.updateCurrentState(v, index);

			// 履歴を記憶
			esm.saveHistoryState();			


			// null遷移
			for(IVertex cv : esm.getCurrentState(index)){
				ITransition[] cvts = cv.getOutgoings();
				System.out.println("nvts size=" + cvts.length);

				// 出力遷移がなければ、親状態のnull遷移を確認する
				if(cvts.length == 0){
					continue;
				}

				// 出力遷移があれば、
				for(ITransition cvt : cvts){
					if(ExecStateMachine.isNullTransition(cvt)){

						v = cvt.getTarget();

						goTransition(cvt, v, index);

						t = cvt;

						break;
					}
				}
				break;
			}

			// 状態の変化がなければ終了
			if(v == previousVertex){
				break;
			}

		} // for GO_NEXT_VERTEX_LIMIT times

	}

	private void goNext(ITransition t) {
		
		// 状態に入ったら、開始疑似状態、履歴状態、null遷移で進めるところまで進む
		// 同じ状態を繰り返したら終了。

		// あるいは無限ループを防止するために上限回(GO_NEXT_VERTEX_LIMIT)で終了。
		for(int i = 0; i < GO_NEXT_VERTEX_LIMIT; i++){

			LOOP: for(IVertex v : esm.getStates()){

				System.out.println("goNext:" + i + ",v=" + v.getName());

				// 疑似状態だったら、
				if(v instanceof IPseudostate){
					System.out.println(v.getName() + " is IPseudoState");

					// 新しい状態への入場アクションを記録
					if(esm.isRunning()){
						// TODO 
						//saveEntryActions(esm.getCurrentState(index), esm.getVertexList(v), t);
						//saveEntryActions(esm.getCurrentTreeState(), esm.getNewTreeState(v), t);
					}

					// 状態の記録
					System.out.println(ExecStateMachine.getVertexName(v));
					execResults.add(ExecStateMachine.getVertexName(v));
					execPresentations.add(getPresentation(v));

					// 履歴を記憶
					esm.saveHistoryState();			

				} 
				// 通常の状態だったら、
				else if(v instanceof IState){
					IState s = (IState)v;
					System.out.println(s.getName() + " is IState");

					// 新しい状態への入場アクションを記録
					// TODO
					//saveEntryActions(esm.getCurrentState(0), esm.getVertexList(v), t);

					// 状態の記録
					System.out.println(ExecStateMachine.getVertexName(v));
					execResults.add(ExecStateMachine.getVertexName(v));
					execPresentations.add(getPresentation(v));

					// 履歴を記憶
					esm.saveHistoryState();			

					// 状態の初期化
					esm.initState(s);

					// 状態に含まれる領域ごとの疑似開始状態へ進む
					List<IPseudostate> pss = esm.goIntoState(s);
					System.out.println(s.getName() + " has " + pss.size() + " pseudostate(s).");
					if(! pss.isEmpty()){
						for(IVertex ps : pss){
							v = ps;

							if(showInitialPseudoState){
								System.out.println(ExecStateMachine.getInitialPseudoStateName(v));
								execResults.add(ExecStateMachine.getInitialPseudoStateName(v));
								execPresentations.add(getPresentation(v));
							}

							esm.pushNextState(v);
						}
						// 複数の次状態があれば一旦枠から出て再開
						break LOOP;
					}
				}
				
				// 履歴状態だったら、履歴へ遷移
				if(v instanceof IPseudostate){
					IVertex hv = esm.getHistoryState((IPseudostate)v);
					if(hv != null){
						v = hv;
						System.out.println(ExecStateMachine.getVertexName(v));
						execResults.add(ExecStateMachine.getVertexName(v));
						execPresentations.add(getPresentation(v));
						
						esm.pushNextState(v);

					}
				}

				// 新しい状態への入場アクションを記録
				// TODO
				// saveEntryActions(esm.getCurrentState(index), esm.getVertexList(v), null);

				// 履歴を記憶
				esm.saveHistoryState();			

				// null遷移
				for(IVertex cv : esm.getVertexList(v)){
					ITransition[] cvts = cv.getOutgoings();
					System.out.println("nvts size=" + cvts.length);

					// 出力遷移がなければ、親状態のnull遷移を確認する
					if(cvts.length == 0){
						continue;
					}

					// 出力遷移があれば、
					for(ITransition cvt : cvts){
						if(ExecStateMachine.isNullTransition(cvt)){

							v = cvt.getTarget();

							goTransition(cvt, v);

							t = cvt;

							esm.pushNextState(v);
							
							break;
						}
					}
					break;
				}

				// 状態の変化がなければ終了
				if(esm.areStatesUpdated()){
					break;
				}

				// 現在の状態を更新
				esm.pushNextState(v);

			} // for GO_NEXT_VERTEX_LIMIT times

		}
		
		// 次の状態を新しい状態にする
		esm.goNextStates();

	}

	// action functions
	private boolean showAction = false;
	private void saveTransitionAction(ITransition t) {
		String tname = ExecStateMachine.getTransitionName(t);
		String actions= t.getAction();

		if(actions.equals("") == false){
			System.out.println(tname + " >>> " + actions);
			actionResults.add(tname + " >>> " + actions);
			actionPresentations.add(getPresentation(t));
			if(showAction){
				execResults.add(tname + " >>> " + actions);
				execPresentations.add(getPresentation(t));
			}
		}
	}

	private void saveEntryAction(IVertex v, ITransition t) {
		// IStateだったら保存
		if(v instanceof IState){
			IState s = (IState)v;
			String sname = ExecStateMachine.getVertexName(s);

			// 元の遷移がない場合は、状態を元にする
			INamedElement beforeNamedElement = (t != null) ? t : v;

			String tname = t != null ? ExecStateMachine.getTransitionName(t) : "";

			String entrys = s.getEntry();
			if(entrys.equals("") == false){
				System.out.println(tname + " >>> " + sname + ":" + entrys);
				actionResults.add(tname + " >>> " + sname + ":" + entrys);
				actionPresentations.add(getPresentation(beforeNamedElement));
				if(showAction){
					execResults.add(tname + " >>> " + sname + ":" + entrys);
					execPresentations.add(getPresentation(beforeNamedElement));
				}
			}

			String dos = s.getDoActivity();
			if(dos.equals("") == false){
				System.out.println(tname + " >>> " + sname + ":" + dos);
				actionResults.add(tname + " >>> " + sname + ":" + dos);
				actionPresentations.add(getPresentation(beforeNamedElement));
				if(showAction){
					execResults.add(tname + " >>> " + sname + ":" + dos);
					execPresentations.add(getPresentation(beforeNamedElement));
				}
			}
		}
	}

	private void saveExitAction(IVertex v, ITransition t) {
		// IStateだったら保存
		if(v instanceof IState){
			IState s = (IState)v;
			String sname = ExecStateMachine.getVertexName(s);

			String tname = ExecStateMachine.getTransitionName(t);

			String exits = s.getExit();
			if(exits.equals("") == false){
				System.out.println(tname + " >>> " + sname + ":" + exits);
				actionResults.add(tname + " >>> " + sname + ":" + exits);
				actionPresentations.add(getPresentation(t));
				if(showAction){
					execResults.add(tname + " >>> " + sname + ":" + exits);
					execPresentations.add(getPresentation(t));
				}
			}
		}
	}

	// command functions
	private boolean isExecutableCommand(String command){
		// コメント行でない
		if(command.startsWith("//") ){
			return false;
		}
		//　ラベルとIDのセパレーターがある
		if(getCommand(command).length == 2){
			return true;
		}
		return false;
	}

	private static final String COMMANDSEPARATOR = ":";
	private String getCommandString(IPresentation p){
		return (p.getModel() + COMMANDSEPARATOR + p.getID());
	}

	private String[] getCommand(String commandString){
		return commandString
				.split(COMMANDSEPARATOR);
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

	private IPresentation getPresentation(String id){
		IPresentation ret = null;
		try {
			IPresentation[] ps = selectedDiagram.getPresentations();
			for(IPresentation p : ps){
				if(p.getID().equals(id)){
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
		if(showPresentationVertexs ){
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

		if(selectedDiagram instanceof IStateMachineDiagram){
			esm = new ExecStateMachine(((IStateMachineDiagram)selectedDiagram).getStateMachine());
		}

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
