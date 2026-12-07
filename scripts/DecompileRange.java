// DecompileRange.java - decompile functions [start, start+count), chunk output,
// flush frequently so partial work survives cancellation.
//@category Analysis
import ghidra.app.script.GhidraScript;
import ghidra.program.model.listing.*;
import ghidra.app.decompiler.*;
import java.io.*;

public class DecompileRange extends GhidraScript {
    @Override
    public void run() throws Exception {
        int start = Integer.parseInt(getScriptArgs()[0]);
        int count = Integer.parseInt(getScriptArgs()[1]);
        String outFile = getScriptArgs()[2];
        int end = start + count;

        DecompInterface decomp = new DecompInterface();
        decomp.openProgram(currentProgram);
        PrintWriter w = new PrintWriter(new FileWriter(outFile));

        FunctionIterator it = currentProgram.getFunctionManager().getFunctions(true);
        int idx = 0, done = 0, failed = 0;
        long t0 = System.currentTimeMillis();

        while (it.hasNext() && !monitor.isCancelled()) {
            Function f = it.next();
            if (idx < start) { idx++; continue; }
            if (idx >= end) break;
            idx++;
            try {
                DecompileResults res = decomp.decompileFunction(f, 30, monitor);
                if (res.decompileCompleted()) {
                    w.println("==== " + f.getEntryPoint() + " " + f.getName() + " ====");
                    w.println(res.getDecompiledFunction().getC());
                    done++;
                } else failed++;
            } catch (Exception e) { failed++; }
            // flush every 50 so partial file survives cancel
            if (done % 50 == 0) {
                w.flush();
                long sec = (System.currentTimeMillis()-t0)/1000;
                println("PROGRESS idx=" + idx + " done=" + done + " failed=" + failed + " sec=" + sec);
            }
        }
        w.close();
        decomp.dispose();
        println("DONE start=" + start + " done=" + done + " failed=" + failed);
    }
}
