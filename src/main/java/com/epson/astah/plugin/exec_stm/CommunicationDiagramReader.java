package com.epson.astah.plugin.exec_stm;

import java.util.Comparator;
import java.util.StringTokenizer;
import java.util.Vector;

import com.change_vision.jude.api.inf.model.ICommunicationDiagram;
import com.change_vision.jude.api.inf.model.IInteraction;
import com.change_vision.jude.api.inf.model.ILifeline;
import com.change_vision.jude.api.inf.model.IMessage;
import com.change_vision.jude.api.inf.model.IOperation;

/**
 * コミュニケーション図の関連名を読み上げる
 */
public class CommunicationDiagramReader {

	private ICommunicationDiagram diagram = null;

	public CommunicationDiagramReader(ICommunicationDiagram diagram) {
		this.diagram = diagram;
	}
	
	/**
	 * コミュニケーション図に含まれるライフライン数を取得する
	 * @return ライフライン数
	 */
	public int getNumberOfLifelines(){
		IInteraction interaction = diagram.getInteraction();
		return interaction == null ? 0 : interaction.getLifelines().length;
	}
	
	/**
	 * コミュニケーション図に含まれるメッセージ数を取得する
	 * @return メッセージ数
	 */
	public int getNumberOfMessages(){
		IInteraction interaction = diagram.getInteraction();
		return interaction == null ? 0 : interaction.getMessages().length;
	}

	public String read(){
		String message = "";

		IInteraction interaction = diagram.getInteraction();
		if(interaction != null){
			IMessage[] messages = interaction.getMessages();

			message += "=====" + System.lineSeparator();

			// メッセージをインデックス順にソート
			Vector<IMessage> vm = new Vector<IMessage>();
			for(IMessage m: messages){
				vm.add(m);
			}
			vm.sort(new Comparator<IMessage>(){
				public int compare(IMessage o1, IMessage o2) {
					StringTokenizer st1 = new StringTokenizer(o1.getIndex(), ".");
					StringTokenizer st2 = new StringTokenizer(o2.getIndex(), ".");

					while(st1.hasMoreTokens()){
						if(st2.hasMoreTokens()){
							int i1 = Integer.parseInt(st1.nextToken());
							int i2 = Integer.parseInt(st2.nextToken());
							if(i1 < i2){
								return -1;
							} else if(i1 > i2){
								return 1;
							}
						} else {
							return 1;
						}
					}
					if(st2.hasMoreTokens()){
						return -1;
					} else {
						return 0;
					}
				}});

			// メッセージを表示
			for(IMessage m: vm){

				// インデックスを段下げ表示
				StringTokenizer st = new StringTokenizer(m.getIndex(), ".");
				for(int i = 0; i < st.countTokens(); i++){
					message += " "; 
				}
				message += m.getIndex();
				
				// メッセージの送信者、受信者を表示
				String source = "";
				if(m.getSource() instanceof ILifeline){
					ILifeline s = (ILifeline)m.getSource();
					source = s.getName() + "[" + s.getBase().getName() + "]";
				}

				String target = "";
				if(m.getTarget() instanceof ILifeline){
					ILifeline t= (ILifeline)m.getTarget();
					target = t.getName() + "[" + t.getBase().getName() + "]";
				}
				
				message += ": " + source + "は、" + target + "を(から)" + m.getName();

				// クラスに定義されたOperationになっているかどうかを表示
				IOperation operation = m.getOperation();
				if(operation != null){
					message += " ○" + System.lineSeparator();
				} else {
					message += " ×" + System.lineSeparator();
				}
			}
		}

		return message;
	}
}
