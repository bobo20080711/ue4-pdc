// BatchDecompile.java - Ghidra headless script to decompile ALL functions
// and dump pseudo-C to a file, in ranges to avoid huge single output.
//@category Analysis
import ghidra.app.script.GhidraScript;
import ghidra.program.model.listing.*;
import ghidra.program.model.address.*;
import ghidra.app.decompiler.*;
import java.io.*;

public class BatchDecompile extends GhidraScript {
    @Override
    public void run() throws Exception {
        int batchStart = Integer.parseInt(getScriptArgs()[0]);
        int batchCount = Integer.parseInt(getScriptArgs()[1]);
        String outFile = getScriptArgs()[2];

        DecompInterface decomp = new DecompInterface();
        decomp.openProgram(currentProgram);

        java.io.PrintWriter w = new java.io.PrintWriter(new java.io.FileWriter(outFile, true));
        FunctionIterator it = currentProgram.getFunctionManager().getFunctions(true);
        int idx = 0, done = 0;
        int end = batchStart + batchCount;
        while (it.hasNext() && !monitor.isCancelled()) {
            Function f = it.next();
            if (idx < batchStart) { idx++; continue; }
            if (idx >= end) break;
            idx++;
            try {
                DecompileResults res = decomp.decompileFunction(f, 60, monitor);
                if (res.decompileCompleted()) {
                    String c = res.getDecompiledFunction().getC();
                    w.println("==== " + f.getEntryPoint() + " " + f.getName() + " ====");
                    w.println(c);
                    w.flush();
                    done++;
                }
            } catch (Exception e) { }
            if (done % 50 == 0) println("decompiled " + done + " functions (idx " + idx + ")");
        }
        w.close();
        decomp.dispose();
        println("DONE batch=" + batchStart + " count=" + batchCount + " decompiled=" + done);
    }
}
