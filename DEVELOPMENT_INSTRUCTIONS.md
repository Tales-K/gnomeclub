# Development Instructions for GnomeClub

## AI Assistant Rules

### ❌ DO NOT CREATE Unless Requested:
- Markdown files (`.md`)
- Shell scripts (`.sh`, `.bash`)
- Documentation files

### ✅ ALWAYS Follow This Process:

1. **Save logs to files** - Terminal output doesn't work in this IDE
2. **Read log files** - Use `read_file log/filename.log`
3. **Fix issues** - Make targeted changes
4. **Verify** - Compile and check logs again

## Essential Commands

```bash
# Compile and save log
mvn clean compile -DskipTests > log/compile.log 2>&1

# Read the log
read_file log/compile.log

# Check for "BUILD SUCCESS" or errors
```

## Key Technical Points

### EDN Keywords
- EDN map keys are `Keyword` objects, NOT strings
- Use `mapper.keyword("key-name")` to create proper keys
- Import: `import us.bpsm.edn.Keyword;`

### JSONB Validation
- Always validate before saving: `validator.validateMapForJsonb()`
- Null keys are filtered automatically (logged as warning)

### Service Architecture
- `OrcbrewParserService` - Orchestrator
- `EdnToJsonMapper` - EDN ↔ JSON conversion  
- `JsonValidator` - Pre-save validation
- `EntityParserService` - Entity parsing

### Common Errors
1. "null value in column" → Extraction failed, check keyword usage
2. "Null key for a Map" → Filter null keys in `convertToMap()`
3. "cannot be transformed to String" → Missing conversion in `convertValue()`

## Workflow

1. Make changes
2. `mvn clean compile -DskipTests > log/compile.log 2>&1`
3. `read_file log/compile.log`
4. Look for BUILD SUCCESS or fix errors
5. Test with curl
6. Check application logs: `tail -100 log/spring-boot.log`

---

**Remember:** Always save to `log/` and read files. Don't create docs unless asked.

