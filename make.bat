IF EXIST skyway.dsk GOTO :dsk1ok
xdm99.py skyway.dsk --initialize DSSD -n SKYWAY
:dsk1ok

IF EXIST skyway80.dsk GOTO :dsk2ok
xdm99.py skyway80.dsk --initialize DSDD -n SKYWAY
xdm99.py skyway80.dsk --set-geometry 2S1D80T
:dsk2ok

xas99.py -R -q -L skyway.lst src/skyway.a99
@IF %ERRORLEVEL% NEQ 0 GOTO :end

xdm99.py skyway.dsk -a skyway.obj -f DF80 -n SKYWAY3

xas99.py -R -i -q src/skyway.a99 -o bin/skyway

xdm99.py skyway.dsk -a bin/skyway -n SKYWAY
xdm99.py skyway80.dsk -a bin/skyway -n SKYWAY

xdm99.py skyway.dsk -a bin/skywaz -n SKYWAZ
xdm99.py skyway80.dsk -a bin/skywaz -n SKYWAZ

xdm99.py skyway.dsk -a bin/skywa{ -n SKYWA[
xdm99.py skyway80.dsk -a bin/skywa{ -n SKYWA[

java -jar tools/ea5tocart.jar bin/skyway "SKYWAY" > make.log
copy bin\skyway8.bin .

WHERE jar
@IF %ERRORLEVEL% NEQ 0 GOTO :end
jar -cvf skyway.rpk skyway8.bin layout.xml > make.log

:end
