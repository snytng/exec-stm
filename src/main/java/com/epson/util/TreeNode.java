package com.epson.util;

import java.util.ArrayList;
import java.util.List;

public class TreeNode<T> implements Cloneable {
	private TreeNode<T> parent = null;
	private T value = null;
	private List<TreeNode<T>> children = new ArrayList<TreeNode<T>>();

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
	
	public int subNodeSize(){
		return children.size();
	}

	public TreeNode<T> addSubNode(T value) {
		TreeNode<T> newChild = new TreeNode<T>(this, value);
		children.add(newChild);
		return newChild;
	}

	public void removeSubNodes() {
		children = new ArrayList<TreeNode<T>>();
	}

	public void replaceNode(T value) {
		this.value = value;
	}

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

	public List<TreeNode<T>> getSubNodes(){
		return children;
	}

	public List<TreeNode<T>> getAllNodes() {
		List<TreeNode<T>> ret = new ArrayList<TreeNode<T>>();

		ret.add(this);
		for(int i = this.children.size() - 1; i >= 0; i--){
			ret.addAll(0, this.children.get(i).getAllNodes());
		}

		return ret;
	}
	
	public List<T> getAll(){
		List<T> ret = new ArrayList<T>();
		List<TreeNode<T>> tns = this.getAllNodes();
		for(TreeNode<T> tn : tns){
			ret.add(tn.value);
		}
		return ret;
	}
	
	public String toString(){
		return value.toString();
	}

}
