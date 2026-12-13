SRC := main.qd
OUT_DIR := quarkdown-output
PDF := report.pdf
DEPS := $(SRC) $(wildcard diagrams/*)

QD_FLAGS := -o $(OUT_DIR)
PDF_FLAGS := -o . --out-name $(basename $(PDF)) --pdf --pdf-no-sandbox

.PHONY: all pdf html preview watch clean

all: pdf

pdf: $(PDF)

$(PDF): $(DEPS)
	quarkdown c $(SRC) $(PDF_FLAGS)

html:
	quarkdown c $(SRC) $(QD_FLAGS)

preview:
	quarkdown c $(SRC) $(QD_FLAGS) -p -w

watch:
	quarkdown c $(SRC) $(PDF_FLAGS) -w
	
remake:
	$(MAKE) -s clean
	$(MAKE) -s all

clean:
	rm -rf $(OUT_DIR) $(PDF)

	
