import ghidra.app.script.GhidraScript;
import ghidra.GhidraApplicationLayout;
import ghidra.base.project.GhidraProject;
import ghidra.framework.Application;
import ghidra.framework.HeadlessGhidraApplicationConfiguration;
import ghidra.program.model.data.*;
import ghidra.program.model.listing.CommentType;
import ghidra.program.model.symbol.SourceType;

public class ApplyVikingEntityMap extends GhidraScript {
    private static final String SHA256 =
        "5f5f86ae9f9301140dd4885e1c0a30975429e7844e7aece83509db2d0e59ede0";

    public static void main(String[] args) throws Exception {
        Application.initializeApplication(new GhidraApplicationLayout(new java.io.File(args[0])),
            new HeadlessGhidraApplicationConfiguration());
        var project = GhidraProject.openProject(args[1], "Viking");
        try {
            var program = project.openProgram("/", "viking.exe", false);
            if (args.length == 4 && args[2].equals("inventory")) {
                exportInventory(program, java.nio.file.Path.of(args[3]));
                return;
            }
            ApplyVikingEntityMap applier = new ApplyVikingEntityMap() {
                @Override public void println(String message) {
                    System.out.println(message);
                }
            };
            applier.currentProgram = program;
            int transaction = program.startTransaction("Apply Viking entity map");
            boolean verified = false;
            try {
                if (args.length == 4 && args[2].equals("scheduler")) {
                    applier.applyScheduler(java.nio.file.Path.of(args[3]));
                } else if (args.length < 3 || !args[2].equals("verify")) {
                    applier.run();
                }
                applier.verify();
                verified = true;
            } finally {
                program.endTransaction(transaction, verified);
            }
            if (args.length < 3 || !args[2].equals("verify")) {
                project.save(program);
                System.out.println("Saved Viking entity annotations.");
            }
        } finally {
            project.close();
        }
    }

    private void applyScheduler(java.nio.file.Path table) throws Exception {
        if (!SHA256.equalsIgnoreCase(currentProgram.getExecutableSHA256())) {
            throw new IllegalStateException("The open program is not the verified Viking PC build.");
        }
        var space = currentProgram.getAddressFactory().getDefaultAddressSpace();
        var functions = currentProgram.getFunctionManager();
        int created = 0;
        int labeled = 0;
        for (String line : java.nio.file.Files.readAllLines(table).stream().skip(1).toList()) {
            String[] fields = line.replace("\"", "").split(",", -1);
            if (fields[2].isEmpty()) {
                continue;
            }
            var address = space.getAddress(Long.parseLong(fields[2], 16));
            if (functions.getFunctionContaining(address) == null) {
                var monitor = ghidra.util.task.TaskMonitor.DUMMY;
                new ghidra.app.cmd.disassemble.DisassembleCommand(address, null, true)
                    .applyTo(currentProgram, monitor);
                if (new ghidra.app.cmd.function.CreateFunctionCmd(address)
                        .applyTo(currentProgram, monitor)) {
                    created++;
                }
            }
            label(fields[2], "Task_" + fields[0],
                "Callback registered by the PC scheduler for " + fields[0] + ".");
            labeled++;
        }
        println("Added " + labeled + " scheduler task labels and " + created + " function entries.");
    }

    private static void exportInventory(ghidra.program.model.listing.Program program,
            java.nio.file.Path destination) throws Exception {
        if (!SHA256.equalsIgnoreCase(program.getExecutableSHA256())) {
            throw new IllegalStateException("The open program is not the verified Viking PC build.");
        }
        int functions = 0;
        int named = 0;
        int thunks = 0;
        try (var writer = java.nio.file.Files.newBufferedWriter(destination)) {
            writer.write("Address,Name,NameSource,BodyBytes,Thunk\n");
            for (var function : program.getFunctionManager().getFunctions(true)) {
                var source = function.getSymbol().getSource();
                var name = function.getName().replace("\"", "\"\"");
                writer.write(String.format("%s,\"%s\",%s,%d,%s%n", function.getEntryPoint(),
                    name, source.name(), function.getBody().getNumAddresses(), function.isThunk()));
                functions++;
                if (source == SourceType.USER_DEFINED) {
                    named++;
                }
                if (function.isThunk()) {
                    thunks++;
                }
            }
        }
        System.out.printf("Inventoried %d functions, %d user-defined names, %d thunks.%n",
            functions, named, thunks);
    }

    private void verify() {
        var address = currentProgram.getAddressFactory().getDefaultAddressSpace();
        for (String name : new String[]{"EntityRecordHeader", "LevelSpawnGroupRecord",
                "RuntimeSpawnGroup", "CharacterTypeResource", "AnimationSlotMapping"}) {
            if (currentProgram.getDataTypeManager().getDataType("/Viking/" + name) == null) {
                throw new IllegalStateException("Missing /Viking/" + name);
            }
        }
        var symbol = currentProgram.getSymbolTable().getSymbols("PrepareGroupMemberSpawn");
        if (!symbol.hasNext() || !symbol.next().getAddress().equals(address.getAddress(0x535c80L))) {
            throw new IllegalStateException("Missing or misplaced group spawn label");
        }
        println("Verified five data types and the group spawn label.");
    }

    private void label(String offset, String name, String note) throws Exception {
        var address = currentProgram.getAddressFactory().getDefaultAddressSpace()
            .getAddress(Long.parseLong(offset, 16));
        var function = getFunctionAt(address);
        if (function != null && function.getSymbol().getSource() != SourceType.USER_DEFINED) {
            function.setName(name, SourceType.USER_DEFINED);
        } else if (getSymbolAt(address) == null ||
                   !getSymbolAt(address).getName().equals(name)) {
            currentProgram.getSymbolTable().createLabel(address, name, SourceType.USER_DEFINED);
        }
        var listing = currentProgram.getListing();
        var comment = listing.getComment(CommentType.PLATE, address);
        if (comment == null || !comment.contains(note)) {
            listing.setComment(address, CommentType.PLATE,
                comment == null ? note : comment + "\n" + note);
        }
        println(offset + " " + name);
    }

    private StructureDataType struct(String name, int size) {
        return new StructureDataType(new CategoryPath("/Viking"), name, size);
    }

    private void saveType(StructureDataType type) {
        currentProgram.getDataTypeManager().resolve(type, DataTypeConflictHandler.KEEP_HANDLER);
        println(type.getPathName() + " (" + type.getLength() + " bytes)");
    }

    private void field(StructureDataType structure, int offset, DataType type, String name) {
        structure.replaceAtOffset(offset, type, type.getLength(), name, null);
    }

    @Override
    public void run() throws Exception {
        if (!SHA256.equalsIgnoreCase(currentProgram.getExecutableSHA256())) {
            throw new IllegalStateException("The open program is not the verified Viking PC build.");
        }
        label("005c89b0", "LoadLevelEntityFile", "Loads ENTITIES\\TEST.ENT and checks format 132.");
        label("0049c580", "DispatchLevelEntityRecords", "Records begin with byte length and dispatch tag.");
        label("0049dd88", "LevelEntityDispatchTable", "Dispatch entries for tags 0 through 301.");
        label("00599ee0", "CreateLevelSpawnGroup", "Tag 76. File type IDs at +0xb4; member counts at +0xc4 in 4-byte slots.");
        label("00576ee0", "InitializeSpawnGroup", "Copies configuration to group +0xe0.");
        label("00535c80", "PrepareGroupMemberSpawn", "Uses group type IDs at +0x13c and 16-bit counts at +0x14c.");
        label("0055f590", "SpawnCharacterFromWrapper", "Stores the returned character at wrapper +0x88.");
        label("005117f0", "AcquireAndInitializeCharacter", "Selects a character pool slot and forwards requested type and configuration.");
        label("0057a6c0", "InitializeCharacterFromType", "Selects a 20-byte-stride character resource record.");
        label("0050d510", "SetCharacterAnimationResource", "Controller +0x24 is character +0x1d4.");
        label("0051d330", "LoadLevelCharacterTypes", "Reads little-endian type IDs from CHAR_TYPES.BIN.");
        label("004c4eb0", "BuildAnimationResource", "Fills 1556 clip pointers starting at +0x8c.");
        label("0062c5c0", "FindAnimationClipForSetAndSlot", "Resolves an animation bank mapping to a loaded clip pointer.");
        label("004b83e0", "CreateLevelBooleanCondition",
            "Tag 151. Copies mode, threshold, branch IDs, and 15 input IDs to the runtime condition.");
        label("00421ea0", "EvaluateLevelBooleanCondition",
            "Reads current boolean values and dispatches the selected true or false entity.");
        label("00473970", "CreateSavedLevelBoolean",
            "Tag 150. Initializes default and current values from record +0x58.");
        label("00498c70", "RestoreSavedLevelBoolean",
            "Restores current value at +0x1d from the save table or registers the default.");
        label("0045b080", "CreateBigBattleState", "Tag 267. Constructs the 40-byte battle state object.");
        label("00422810", "ActivateBigBattleState", "Writes the active battle object to 0090b7a0.");
        label("004dcc20", "DeactivateBigBattleState", "Clears the active battle object at 0090b7a0.");
        label("0045c2e0", "EvaluateEntityCounter", "Dispatches the counter target when its value equals the threshold.");
        label("005c7140", "DispatchEntityActions", "Tag 24. Applies one action opcode to each target in the second-section list.");
        label("005659d9", "DispatchCutsceneStartupEvent", "Queues the optional entity ID from cutscene object +0x34.");
        label("0060bb10", "ResolveMapIconEntityReferences", "Resolves the file reference from object +0x98 into a runtime entity pointer at +0x7c.");
        label("00446590", "ConfirmSelectedMapIcon", "UI command 43. Validates the selection and dispatches the selected map icon's entity.");

        var dword = DWordDataType.dataType;
        var word = WordDataType.dataType;
        var header = struct("EntityRecordHeader", 8);
        field(header, 0, dword, "byteLength");
        field(header, 4, dword, "dispatchTag");
        saveType(header);

        var record = struct("LevelSpawnGroupRecord", 0x170);
        field(record, 0, header, "header");
        for (int i = 0; i < 4; i++) {
            field(record, 0xb4 + i * 4, dword, "characterType" + i);
            field(record, 0xc4 + i * 4, word, "memberCount" + i);
        }
        saveType(record);

        var group = struct("RuntimeSpawnGroup", 0x440);
        field(group, 0x13c, new ArrayDataType(dword, 4, 4), "characterTypes");
        field(group, 0x14c, new ArrayDataType(word, 4, 2), "memberCounts");
        field(group, 0x3fc, word, "currentMemberIndex");
        saveType(group);

        var resource = struct("CharacterTypeResource", 0x14);
        field(resource, 0x0c, new PointerDataType(null, 4), "animationResource");
        saveType(resource);

        var mapping = struct("AnimationSlotMapping", 12);
        field(mapping, 0, dword, "animationSetId");
        field(mapping, 4, dword, "slotId");
        field(mapping, 8, dword, "clipIndex");
        saveType(mapping);
    }
}
