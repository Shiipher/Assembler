// import java.util.*;
// import java.io.FileReader;
// import java.io.FileWriter;
// import java.io.BufferedReader;
// import java.io.BufferedWriter; 
// import java.io.IOException;

// public class Pass1asm {
// 	int lc=0;
// 	int newptr=0,pre=0;
// 	int libtab_ptr=0,pooltab_ptr=0;
// 	int symIndex=0,litIndex=0;
// 	LinkedHashMap<String, Tables> SYMTAB;
// 	ArrayList<Tables> LITTAB;
// 	ArrayList<Integer> POOLTAB;
// 	private BufferedReader br;

// 	public Pass1asm()
// 	{
// 		SYMTAB =new LinkedHashMap<>();
// 		LITTAB=new ArrayList<>();
// 		POOLTAB=new ArrayList<>();
// 		lc=0;
// 		POOLTAB.add(0);
// 	}
// 	public static void main(String[] args) {
// 		Pass1asm one=new Pass1asm();
// 		try
// 		{
// 			one.parseFile();
// 		}
// 		catch (Exception e) {
// 			System.out.println("Error: "+e); 
// 		}
// 	}
// 	public void parseFile() throws Exception
// 	{
// 		String prev="";
// 		String line,code;
// 		br = new BufferedReader(new FileReader("input.txt"));
// 		BufferedWriter bw=new BufferedWriter(new FileWriter("IC.txt"));
// 		OPtable lookup=new OPtable();
// 		//bw.write("Intermediate Code\n\n");
// 		System.out.println("\nIntermediate Code");
// 		while((line=br.readLine())!=null)
// 		{
			
// 			String parts[]=line.split("\\s+");
// 			if(!parts[0].isEmpty()) //processing of label
// 			{
// 				if(SYMTAB.containsKey(parts[0]))
// 					SYMTAB.put(parts[0], new Tables(parts[0], lc, SYMTAB.get(parts[0]).getIndex()));
// 				else
// 					SYMTAB.put(parts[0],new Tables(parts[0], lc, ++symIndex));
// 			}

// 			if(parts[1].equals("LTORG") || parts[1].equals("END"))
// 			{
// 				int x=libtab_ptr-newptr;
// 				if(pre!=0 && pre<libtab_ptr ){
// 				pooltab_ptr++;
// 				POOLTAB.add(x);}
// 				pre=libtab_ptr;
// 				int ptr=POOLTAB.get(pooltab_ptr);
// 				for(int j=ptr;j<libtab_ptr;j++)
// 				{
// 					LITTAB.set(j, new Tables(LITTAB.get(j).getSymbol(),lc));
// 					code="(DL,02)\t(C,"+LITTAB.get(j).symbol+")";
// 					bw.write(code+"\n");
// 					lc++;
// 				}
// 				newptr=0;

// 				if(parts[1].equals("END"))
// 				{
// 					code="(AD,02)";
// 					bw.write(code+"\n");
// 					break;
// 				}

// 			}
// 			if(parts[1].equals("START"))
// 			{
// 				lc=expr(parts[2]);
// 				code="(AD,01)\t(C,"+lc+")";
// 				bw.write(code+"\n");
// 				prev="START";
// 			}
			
// 			if(parts[1].equals("ORIGIN"))
// 			{
// 				lc=expr(parts[2]);
// 				if(parts[2].contains("+"))
// 				{
// 					//lc=expr(parts[2]);
// 					String splits[]=parts[2].split("\\+"); //Same for - SYMBOL //Add code
// 					int x=SYMTAB.get(splits[0]).getAddess()+Integer.parseInt(splits[1]);
// 					code="(AD,03)\t(C,"+x+")";
// 					bw.write(code+"\n");
// 				}
// 				else if(parts[2].contains("-"))
// 				{
					
// 					String splits[]=parts[2].split("\\-"); //Same for - SYMBOL //Add code
// 					int x=SYMTAB.get(splits[0]).getAddess()-Integer.parseInt(splits[1]);
// 					code="(AD,03)\t(C,"+x+")";
// 					bw.write(code+"\n");
// 				}
				
// 			}

// 			//Now for EQU
// 			if(parts[1].equals("EQU"))
// 			{
// 				int loc=expr(parts[2]);
// 				if(parts[2].contains("+"))
// 				{
// 					String splits[]=parts[2].split("\\+");
// 					int x=SYMTAB.get(splits[0]).getAddess()+Integer.parseInt(splits[1]);
// 					code="(AD,04)\t(C,"+x+")";

// 				}
// 				else if(parts[2].contains("-"))
// 				{
// 					String splits[]=parts[2].split("\\-");
// 					int x=SYMTAB.get(splits[0]).getAddess()-Integer.parseInt(splits[1]);
// 					code="(AD,04)\t(C,"+x+")";
// 				}
// 				else
// 				{
// 					code="(AD,04)\t(C,"+Integer.parseInt(parts[2]+")");
// 				}
// 				bw.write(code+"\n");
// 				if(SYMTAB.containsKey(parts[0]))
// 					SYMTAB.put(parts[0], new Tables(parts[0],loc,SYMTAB.get(parts[0]).getIndex())) ;
// 				else
// 					SYMTAB.put(parts[0], new Tables(parts[0],loc,++symIndex));	 
// 			}

// 			if(parts[1].equals("DC"))
// 			{
// 				lc++;
// 				int constant=Integer.parseInt(parts[2].replace("'",""));
// 				code="(DL,02)\t(C,"+constant+")";
// 				bw.write(code+"\n");
// 			}
// 			else if(parts[1].equals("DS"))
// 			{
				
// 				int size=Integer.parseInt(parts[2].replace("'", ""));

// 				code="(DL,01)\t(C,"+size+")";
// 				bw.write(code+"\n");
// 				/*if(prev.equals("START"))
// 				{
// 					lc=lc+size-1;//System.out.println("here");
					
// 				}
// 				else
// */					lc=lc+size;
// 				prev="";
// 			}
// 			if(lookup.getMnemonic(parts[1]).equals("IS"))
// 			{
// 				code="(IS,0"+lookup.getOpcode(parts[1])+")\t";
// 				int j=2;
// 				String code2="";
// 				while(j<parts.length)
// 				{
// 					parts[j]=parts[j].replace(",", "");
// 					if(lookup.getMnemonic(parts[j]).equals("RG"))
// 					{
// 						code2+="(RG,0"+lookup.getOpcode(parts[j])+")\t";
// 					}
// 					else if(lookup.getMnemonic(parts[j]).equals("CC"))
// 					{
// 						code2+="(CC,0"+lookup.getOpcode(parts[j])+")\t";
// 					}
// 					else
// 					{
// 						if(parts[j].contains("="))
// 						{
// 							parts[j]=parts[j].replace("=", "").replace("'", "");
// 							code2+="(L,"+(litIndex)+")";
// 							LITTAB.add(new Tables(parts[j], -1,++litIndex));
// 							libtab_ptr++;
// 							newptr++;
// //							code2+="(L,"+(litIndex)+")";
// 						}
// 						else if(SYMTAB.containsKey(parts[j]))
// 						{
// 							int ind=SYMTAB.get(parts[j]).getIndex();
// 							code2+= "(S,0"+ind+")"; 
// 						}
// 						else
// 						{
// 							SYMTAB.put(parts[j], new Tables(parts[j],-1,++symIndex));
// 							int ind=SYMTAB.get(parts[j]).getIndex();
// 							code2+= "(S,0"+ind+")";
// 						}
// 					}
// 					j++;
// 				}
// 				lc++;
// 				code=code+code2;
// 				bw.write(code+"\n");
// 			}

// 		}
// 		bw.close();
// 		printIC();
// 		printSYMTAB();
// 		//Printing Literal table
// 		PrintLITTAB();
// 		printPOOLTAB();
// 	}
// 	private String x(String string) {
// 		// TODO Auto-generated method stub
// 		return null;
// 	}
// 	void printIC() throws Exception
// 	{
// 		BufferedReader br = new BufferedReader(new FileReader("IC.txt"));
// 		String line = br.readLine();
// 		while(line != null)
// 		{
// 		  System.out.println(line);
// 		  line = br.readLine();
// 		}
// 		br.close();
// 	}
// 	void PrintLITTAB() throws IOException
// 	{
// 		BufferedWriter bw=new BufferedWriter(new FileWriter("LITTAB.txt"));
// 		System.out.println("\nLiteral Table");
// 		System.out.println("Index\tLiteral\tAddress");
// 		//bw.write("\nLiteral Table\n");
// 		//Processing LITTAB
// 		for(int i=0;i<LITTAB.size();i++)
// 		{
// 			Tables row=LITTAB.get(i);
// 			System.out.println(i+"\t"+row.getSymbol()+"\t"+row.getAddess());
// 			bw.write((i+1)+"\t"+row.getSymbol()+"\t"+row.getAddess()+"\n");
// 		}
// 		bw.close();
// 	}
// 	void printPOOLTAB() throws IOException
// 	{
// 		BufferedWriter bw=new BufferedWriter(new FileWriter("POOLTAB.txt"));
// 		System.out.println("\nPOOLTAB");
// 		System.out.println("Index\tLitIndex");
// 		//bw.write("\nPOOLTAB\n");
// 		//bw.write("Index\t#first\n");
// 		if(libtab_ptr==0)
// 		POOLTAB.clear();
		
// 		for (int i = 0; i < POOLTAB.size(); i++) {
// 			System.out.println(i+"\t"+POOLTAB.get(i));
// 			bw.write(i+"\t"+POOLTAB.get(i)+"\n");
// 		}
// 		bw.close();
// 	}
// 	void printSYMTAB() throws IOException
// 	{
// 		BufferedWriter bw=new BufferedWriter(new FileWriter("SYMTAB.txt"));
// 		//Printing Symbol Table
// 		java.util.Iterator<String> iterator = SYMTAB.keySet().iterator();
// 		System.out.println("\nSYMBOL TABLE");
// 		System.out.println("Index\tSymbol\tAddress");
// 		//bw.write("\nSYMBOL TABLE\n");
// 		while (iterator.hasNext()) {
// 			String key = iterator.next().toString();
// 			Tables value = SYMTAB.get(key);

// 			System.out.println(value.getIndex()+"\t" + value.getSymbol()+"\t"+value.getAddess());
// 			bw.write(value.getIndex()+"\t" + value.getSymbol()+"\t"+value.getAddess()+"\n");
// 		}
// 		bw.close();
// 	}
// 	public int expr(String str)
// 	{
// 		int temp=0;
// 		if(str.contains("+"))
// 		{
// 			String splits[]=str.split("\\+");
// 			temp=SYMTAB.get(splits[0]).getAddess()+Integer.parseInt(splits[1]);
// 		}
// 		else if(str.contains("-"))
// 		{
// 			String splits[]=str.split("\\-");
// 			temp=SYMTAB.get(splits[0]).getAddess()-(Integer.parseInt(splits[1]));
// 		}
// 		else
// 		{
// 			temp=Integer.parseInt(str);
// 		}
// 		return temp;
// 	}
// }


import java.io.*;
import java.util.*;

public class Pass1asm {
    int lc = 0;
    int symIndex = 0;
    int litIndex = 0;
    int pooltab_ptr = 0;

    LinkedHashMap<String, Tables> SYMTAB = new LinkedHashMap<>();
    ArrayList<Tables> LITTAB = new ArrayList<>();
    ArrayList<Integer> POOLTAB = new ArrayList<>();

    public Pass1asm() {
        POOLTAB.add(0);
    }

    public static void main(String[] args) {
        Pass1asm p1 = new Pass1asm();
        try {
            p1.parseFile();
        } catch (Exception e) {
            System.out.println("Error: " + e);
            e.printStackTrace();
        }
    }

    public void parseFile() throws Exception {
        BufferedReader br = new BufferedReader(new FileReader("input.txt"));
        BufferedWriter bw = new BufferedWriter(new FileWriter("IC.txt"));
        OPtable optab = new OPtable();

        System.out.println("\nIntermediate Code");

        String line;
        while ((line = br.readLine()) != null) {
            line = line.trim();
            if (line.isEmpty()) continue;

            String[] tok = line.split("\\s+");
            if (tok.length < 1) continue;

            // Handle label if present
            String label = "";
            String mnemonic = "";
            int i = 0;
            if (optab.getMnemonic(tok[0]).equals("") &&
                !tok[0].equals("START") && !tok[0].equals("END") &&
                !tok[0].equals("LTORG") && !tok[0].equals("ORIGIN") &&
                !tok[0].equals("EQU") && !tok[0].equals("DS") &&
                !tok[0].equals("DC")) {
                label = tok[0];
                mnemonic = tok[1];
                i = 2;
                if (!SYMTAB.containsKey(label))
                    SYMTAB.put(label, new Tables(label, lc, ++symIndex));
                else
                    SYMTAB.get(label).setAddress(lc);
            } else {
                mnemonic = tok[0];
                i = 1;
            }

            // --- Assembler Directives ---
            if (mnemonic.equals("START")) {
                lc = Integer.parseInt(tok[i]);
                bw.write("(AD,01)\t(C," + lc + ")\n");
                continue;
            }

            if (mnemonic.equals("END") || mnemonic.equals("LTORG")) {
                int start = POOLTAB.get(pooltab_ptr);
                for (int j = start; j < LITTAB.size(); j++) {
                    Tables t = LITTAB.get(j);
                    if (t.getAddess() == -1) {
                        t.setAddress(lc++);
                    }
                    bw.write("(DL,02)\t(C," + t.getSymbol() + ")\n");
                }
                POOLTAB.add(LITTAB.size());
                pooltab_ptr++;
                if (mnemonic.equals("END")) {
                    bw.write("(AD,02)\n");
                    break;
                }
                continue;
            }

            if (mnemonic.equals("ORIGIN")) {
                lc = expr(tok[i]);
                bw.write("(AD,03)\t(C," + lc + ")\n");
                continue;
            }

            if (mnemonic.equals("EQU")) {
                int val = expr(tok[i]);
                SYMTAB.get(label).setAddress(val);
                bw.write("(AD,04)\t(C," + val + ")\n");
                continue;
            }

            if (mnemonic.equals("DS")) {
                int size = Integer.parseInt(tok[i].replace("'", ""));
                bw.write("(DL,01)\t(C," + size + ")\n");
                lc += size;
                continue;
            }

            if (mnemonic.equals("DC")) {
                int val = Integer.parseInt(tok[i].replace("'", ""));
                bw.write("(DL,02)\t(C," + val + ")\n");
                lc++;
                continue;
            }

            // --- Imperative Statements ---
            if (optab.getMnemonic(mnemonic).equals("IS")) {
                int opcode = optab.getOpcode(mnemonic);
                String icLine = "(IS,0" + opcode + ")\t";

                for (; i < tok.length; i++) {
                    String op = tok[i].replace(",", "").replace("'", "");

                    if (optab.getMnemonic(op).equals("RG")) {
                        icLine += "(RG,0" + optab.getOpcode(op) + ")\t";
                    } else if (optab.getMnemonic(op).equals("CC")) {
                        icLine += "(CC,0" + optab.getOpcode(op) + ")\t";
                    } else if (op.contains("=")) {
                        op = op.replace("=", "");
                        LITTAB.add(new Tables(op, -1, ++litIndex));
                        icLine += "(L," + litIndex + ")\t";
                    } else {
                        if (!SYMTAB.containsKey(op)) {
                            SYMTAB.put(op, new Tables(op, -1, ++symIndex));
                        }
                        icLine += "(S,0" + SYMTAB.get(op).getIndex() + ")\t";
                    }
                }
                bw.write(icLine + "\n");
                lc++;
            }
        }

        bw.close();
        br.close();
        printIC();
        printSYMTAB();
        printLITTAB();
        printPOOLTAB();
    }

    public int expr(String exp) {
        try {
            if (exp.contains("+")) {
                String[] p = exp.split("\\+");
                return SYMTAB.get(p[0]).getAddess() + Integer.parseInt(p[1]);
            } else if (exp.contains("-")) {
                String[] p = exp.split("\\-");
                return SYMTAB.get(p[0]).getAddess() - Integer.parseInt(p[1]);
            } else if (SYMTAB.containsKey(exp)) {
                return SYMTAB.get(exp).getAddess();
            } else if (exp.matches("\\d+")) {
                return Integer.parseInt(exp);
            } else return 0;
        } catch (Exception e) {
            System.out.println("⚠️ Error in expression: " + exp);
            return 0;
        }
    }

    void printIC() throws Exception {
        BufferedReader br = new BufferedReader(new FileReader("IC.txt"));
        String s;
        while ((s = br.readLine()) != null)
            System.out.println(s);
        br.close();
    }

    void printLITTAB() throws IOException {
        System.out.println("\nLiteral Table");
        System.out.println("Index\tLiteral\tAddress");
        for (int i = 0; i < LITTAB.size(); i++) {
            Tables t = LITTAB.get(i);
            System.out.println((i + 1) + "\t" + t.getSymbol() + "\t" + t.getAddess());
        }
    }

    void printPOOLTAB() {
        System.out.println("\nPOOLTAB");
        System.out.println("Index\tLitIndex");
        for (int i = 0; i < POOLTAB.size(); i++) {
            System.out.println(i + "\t" + POOLTAB.get(i));
        }
    }

    void printSYMTAB() {
        System.out.println("\nSYMBOL TABLE");
        System.out.println("Index\tSymbol\tAddress");
        for (String key : SYMTAB.keySet()) {
            Tables t = SYMTAB.get(key);
            System.out.println(t.getIndex() + "\t" + t.getSymbol() + "\t" + t.getAddess());
        }
    }
}



