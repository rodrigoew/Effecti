package br.com.medika.effecti.program;

import br.com.sankhya.extensions.actionbutton.AcaoRotinaJava;
import br.com.sankhya.extensions.actionbutton.ContextoAcao;

public class ActionButton implements AcaoRotinaJava {

    @Override
    public void doAction(ContextoAcao arg0) throws Exception {
        new ScheduleAction().onTime(null);
    }
}