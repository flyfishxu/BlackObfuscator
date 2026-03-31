package top.niunaijun.obfuscator;

import com.googlecode.dex2jar.ir.IrMethod;
import com.googlecode.dex2jar.ir.stmt.*;
import top.niunaijun.obfuscator.chain.FlowObfuscator;
import top.niunaijun.obfuscator.chain.IfObfuscator;
import top.niunaijun.obfuscator.chain.SubObfuscator;
import top.niunaijun.obfuscator.chain.base.BaseObfuscatorChain;
import top.niunaijun.obfuscator.chain.base.ObfuscatorChain;

import java.util.*;

public class IRObfuscator {

	private final ObfuscatorConfiguration configuration;
	private final List<ObfuscatorChain> chains;

	public static IRObfuscator create(ObfuscatorConfiguration obf) {
		return new IRObfuscator(obf);
	}

	public IRObfuscator(ObfuscatorConfiguration configuration) {
		this.configuration = configuration;
		this.chains = new LinkedList<>();
		this.chains.add(new FlowObfuscator(configuration));
		this.chains.add(new SubObfuscator(configuration));
		this.chains.add(new IfObfuscator(configuration));
	}

	public void reBuildInstructions(IrMethod ir) {
		if (configuration == null)
			return;

		ObfuscationReport report = configuration.getReport();
		int stmtCount = countStatements(ir);
		report.onVisited(ir.owner, ir.name, stmtCount);
		if (!configuration.accept(ir.owner, ir.name)) {
			report.onSkipped(ir.owner, ir.name, "filtered_by_accept");
			return;
		}

		if (stmtCount > configuration.getMaxMethodInsns()) {
			report.onSkipped(ir.owner, ir.name, "method_too_large:" + stmtCount);
			return;
		}
		report.onAccepted(ir.owner, ir.name);

		for (ObfuscatorChain chain : chains) {
			for (int i = 0; i < configuration.getObfDepth(); i++) {
				if (chain instanceof BaseObfuscatorChain) {
					((BaseObfuscatorChain) chain).beginPass(ir, i);
				}
				List<Stmt> newStmts = new ArrayList<>();
				List<Stmt> origStmts = new ArrayList<>();
				for (Stmt value : ir.stmts) {
					origStmts.add(value);
				}
				try {
					RebuildIfResult rebuildIfResult;
					for (Stmt stmt : ir.stmts) {
						if (chain.canHandle(ir, stmt)) {
							rebuildIfResult = chain.reBuild(ir, stmt, origStmts);
							if (rebuildIfResult != null) {
								newStmts.addAll(rebuildIfResult.getResult());
							}
						} else {
							newStmts.add(stmt);
						}
					}
					chain.reBuildEnd(ir, newStmts, origStmts);
					ir.stmts.clear();
					ir.stmts.addAll(newStmts);
				} catch (Throwable throwable) {
					ObfuscationException exception = new ObfuscationException(
							ir.owner, ir.name, chain.getClass().getSimpleName() + "#pass" + i, throwable);
					report.onFailure(exception);
					if (configuration.isFailOnError()) {
						throw exception;
					}
					return;
				}
				if (!chain.canDepth()) {
					break;
				}
			}
		}
	}

	private int countStatements(IrMethod ir) {
		int count = 0;
		for (Stmt ignored : ir.stmts) {
			count++;
		}
		return count;
	}
}
