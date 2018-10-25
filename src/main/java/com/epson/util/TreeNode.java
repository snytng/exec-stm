package com.epson.util;

import java.util.ArrayList;
import java.util.List;

public class TreeNode<T> implements Cloneable {
	private TreeNode<T> parent = null;
	private T value = null;
	private List<TreeNode<T>> children = new ArrayList<TreeNode<T>>();

	// コンストラクタ
	public TreeNode(){
		this(null);
	}
	
	public TreeNode(T value) {
		this(null, value);
	}

	public TreeNode(TreeNode<T> parent, T value) {
		this.parent = parent;
		this.value = value;
	}
	
	// 情報の取得
	public TreeNode<T> getParent(){
		return parent;
	}

	public T getValue(){
		return value;
	}

	public int size(){
		return getAllNodes().size();
	}
	
	public boolean isEmpty(){
		return (size() == 0);
	}
	
	public List<TreeNode<T>> getSubNodes(){
		return children;
	}
	
	public int subNodeSize(){
		return children.size();
	}

	// 追加、削除
	public TreeNode<T> addSubValue(T value) {
		TreeNode<T> newChild = new TreeNode<T>(this, value);
		return addSubNode(newChild);
	}

	public TreeNode<T> removeSubValue(T value) {
		TreeNode<T> newChild = new TreeNode<T>(this, value);
		return removeSubNode(newChild);
	}

	public TreeNode<T> addSubNode(TreeNode<T> newChild) {
		children.add(newChild);
		return newChild;
	}

	public TreeNode<T> removeSubNode(TreeNode<T> newChild) {
		children.remove(newChild);
		return newChild;
	}

	public void removeSubNodes() {
		children = new ArrayList<TreeNode<T>>();
	}

	public void replaceNode(T value) {
		this.value = value;
	}

	// 足し算、引き算
	public void plusTreeNodes(TreeNode<T> treeNodes){
		
		
	}

	public void subtractTreeNodes(TreeNode<T> treeNodes){
		
		
	}

	
	// コピー

	public TreeNode<T> clone(){
		TreeNode<T> ret = new TreeNode<T>(this.parent, this.value);
		ret.children = clone(this.children);

		return ret;

	}
	
	private List<TreeNode<T>> clone(List<TreeNode<T>> ts){
		List<TreeNode<T>> ret = new ArrayList<TreeNode<T>>();
		for(TreeNode<T> t : ts){
			ret.add(t.clone());
		}
		return ret;
	}
	
	// 全部取得

	public List<TreeNode<T>> getAllNodes() {
		List<TreeNode<T>> ret = new ArrayList<TreeNode<T>>();

		ret.add(this);
		for(int i = this.children.size() - 1; i >= 0; i--){
			ret.addAll(0, this.children.get(i).getAllNodes());
		}

		return ret;
	}
	
	public List<T> getAllValues(){
		List<T> ret = new ArrayList<T>();
		List<TreeNode<T>> tns = this.getAllNodes();
		for(TreeNode<T> tn : tns){
			ret.add(tn.value);
		}
		return ret;
	}
	
	
	// 表示
	public void printTree() {	
		System.out.println(this.value);
		traverse(this);
	}

	private void traverse(TreeNode<T> obj) {
		if (obj != null) {
			for (int i = 0; i < obj.subNodeSize(); i++) {
				System.out.println(obj.children.get(i).value);
				traverse(obj.children.get(i));
			}
		}
		return;
	}

	public String toString(){
		return value.toString();
	}

}
