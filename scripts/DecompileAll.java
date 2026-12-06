// DecompileAll.java - Ghidra headless: decompile ALL functions, chunk output.
//@category Analysis
import ghidra.app.script.GhidraScript;
import ghidra.program.model.listing.*;
import ghidra.app.decompiler.*;
import java.io.*;

public class DecompileAll extends GhidraScript {
    @Override
    public void run() throws Exception {
        String outDir = getScriptArgs()[0];
        int chunkSize = Integer.parseInt(getScriptArgs()[1]);
        new File(outDir).mkdirs();

        DecompInterface decomp = new DecompInterface();
        decomp.openProgram(currentProgram);

        FunctionIterator it = currentProgram.getFunctionManager().getFunctions(true);
        int idx = 0, chunk = 0, done = 0, failed = 0;
        PrintWriter w = null;

        while (it.hasNext() && !monitor.isCancelled()) {
            if (w == null || idx % chunkSize == 0) {
                if (w != null) { w.close(); println("chunk " + chunk + " done"); }
                w = new PrintWriter(new FileWriter(outDir + "/pdc_" + String.format("%04d", chunk) + ".c"));
                chunk++;
            }
            Function f = it.next();
            idx++;
            try {
                DecompileResults res = decomp.decompileFunction(f, 45, monitor);
                if (res.decompileCompleted()) {
                    w.println("==== " + f.getEntryPoint() + " " + f.getName() + " ====");
                    w.println(res.getDecompiledFunction().getC());
                    done++;
                } else failed++;
            } catch (Exception e) { failed++; }
            if (done % 500 == 0) { w.flush(); println("decompiled " + done + " (idx " + idx + ")"); }
        }
        if (w != null) w.close();
        decomp.dispose();
        println("DONE total_funcs=" + idx + " decompiled=" + done + " failed=" + failed + " chunks=" + chunk);
    }
}
