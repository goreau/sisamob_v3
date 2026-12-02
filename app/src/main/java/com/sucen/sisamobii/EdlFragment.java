package com.sucen.sisamobii;

import android.app.AlertDialog;
import android.content.DialogInterface;
import android.os.Bundle;
//import android.app.Fragment;
import androidx.fragment.app.Fragment;


import android.text.Editable;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import java.util.ArrayList;
import java.util.List;

import entidades.Cadastro_edl;
import entidades.Imovel;
import producao.Edl;
import producao.VcImovel;
import utilitarios.MyToast;
import utilitarios.NumberPicker;
import utilitarios.Storage;

public class EdlFragment extends Fragment {
    RadioGroup rgSituacao, rgNivel;
    List<String> valImovel;
    List<String> strCadastro;
    RadioButton chkTrab, chkFech, chkRec, chkSeca, chk50, chkCheia;
    CheckBox chkCb1, chkCb2, chkCb3, chkCb4, chkCb5, chkCb6, chkCb9, chkCb10, chkCb11, chkCb12;
    Button btNovo, btDel;
    AutoCompleteTextView etCadastro;
    EditText etLarva, etPupa, etObs, etOrdem;
    String id_municipio;
    Long idEdt;
    Edl edl;
    int status = 0;

    public EdlFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.activity_edl, container, false);
        idEdt = getArguments() != null ? getArguments().getLong("Id") : 0;
        edl = new Edl(idEdt);

        setupComps(v);
        // Updating the action bar title
        //    getActivity().getActionBar().setTitle("Im�vel");

        return v;
    }

    private void setupComps(View v) {
        etCadastro     = (AutoCompleteTextView) v.findViewById(R.id.etCadastro);
        rgSituacao = (RadioGroup) v.findViewById(R.id.rgSituacao);
        rgNivel = (RadioGroup) v.findViewById(R.id.rgNivelAgua);

        chkTrab = (RadioButton) v.findViewById(R.id.chkTrabalhado);
        chkFech = (RadioButton) v.findViewById(R.id.chkFechado);
        chkRec = (RadioButton) v.findViewById(R.id.chkRecusa);

        chkSeca = (RadioButton) v.findViewById(R.id.chkSeca);
        chk50 = (RadioButton) v.findViewById(R.id.chk50);
        chkCheia = (RadioButton) v.findViewById(R.id.chkCheia);

        chkCb1 = (CheckBox) v.findViewById(R.id.cb1);
        chkCb2 = (CheckBox) v.findViewById(R.id.cb2);
        chkCb3 = (CheckBox) v.findViewById(R.id.cb3);
        chkCb4 = (CheckBox) v.findViewById(R.id.cb4);
        chkCb5 = (CheckBox) v.findViewById(R.id.cb5);
        chkCb6 = (CheckBox) v.findViewById(R.id.cb6);
        chkCb9 = (CheckBox) v.findViewById(R.id.cb9);
        chkCb10 = (CheckBox) v.findViewById(R.id.cb10);
        chkCb11 = (CheckBox) v.findViewById(R.id.cb11);
        chkCb12 = (CheckBox) v.findViewById(R.id.cb12);

        etCadastro = (AutoCompleteTextView) v.findViewById(R.id.etCadastro);
        etLarva = (EditText) v.findViewById(R.id.etLarvas);
        etPupa = (EditText) v.findViewById(R.id.etPupas);
        etObs = (EditText) v.findViewById(R.id.etObservacao);
        etOrdem = (EditText) v.findViewById(R.id.etOrdem);


        etLarva.addTextChangedListener(new TextWatcher() {
            public void afterTextChanged(Editable s) {}

            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {
            }

            public void onTextChanged(CharSequence s, int start,
                                      int before, int count) {
                if (s != null && !s.toString().trim().isEmpty()) {
                    try {
                        int valor = Integer.parseInt(s.toString().trim());
                        chkCb10.setChecked(valor > 0);
                    } catch (NumberFormatException e) {
                        // Caso não seja um número inteiro válido
                        chkCb10.setChecked(false);
                    }
                } else {
                    // Caso o texto seja nulo ou esteja em branco
                    chkCb10.setChecked(false);
                }
            }
        });

        etPupa.addTextChangedListener(new TextWatcher() {
            public void afterTextChanged(Editable s) {}

            public void beforeTextChanged(CharSequence s, int start,
                                          int count, int after) {
            }

            public void onTextChanged(CharSequence s, int start,
                                      int before, int count) {
                if (s != null && !s.toString().trim().isEmpty()) {
                    try {
                        int valor = Integer.parseInt(s.toString().trim());
                        chkCb11.setChecked(valor > 0);
                    } catch (NumberFormatException e) {
                        // Caso não seja um número inteiro válido
                        chkCb11.setChecked(false);
                    }
                } else {
                    // Caso o texto seja nulo ou esteja em branco
                    chkCb11.setChecked(false);
                }
            }
        });

        btNovo = (Button) v.findViewById(R.id.btNovo);
        btNovo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                salvaImovel(v, 2);
            }
        });

        btDel = (Button) v.findViewById(R.id.btExcluiCad);
        btDel.setOnClickListener( new View.OnClickListener() {

            @Override
            public void onClick(View v) {
                deletaImovel(v);
            }
        });

        addItensOnImovel();

        if(idEdt>0){
            Edita(v);
            btDel.setEnabled(true);
        } else {
            etOrdem.setText(novoImovel());
            btDel.setEnabled(false);
        }
    }

    private void Edita(View v){
        int prod = valImovel.indexOf(Integer.toString(edl.getId_cadastro_edl()));
        // spImovel.setSelection(prod);
        etCadastro.setText(strCadastro.get(prod));

        String tiposStr = edl.getOcorrencias(); // ex: "1,3,6"
        String[] tiposArray = tiposStr.split(",");

        ArrayList<Integer> selecionados = new ArrayList<>();
        for (String s : tiposArray) {
            if (!s.isEmpty()) {
                selecionados.add(Integer.parseInt(s));
            }
        }

        LinearLayout container = v.findViewById(R.id.edlLayout);
        // marca os checkboxes
        for (int i = 0; i < container.getChildCount(); i++) {
            View child = container.getChildAt(i);

            if (child instanceof CheckBox) {
                CheckBox cb = (CheckBox) child;
                int codigo = Integer.parseInt(cb.getTag().toString());
                cb.setChecked(selecionados.contains(codigo));
            }
        }

        Storage.insere("agente",edl.getAgente());
        Storage.insere("data",edl.getDt_cadastro());
        Storage.insere("execucao",Integer.toString(edl.getId_execucao()));

        etLarva.setText(String.valueOf(edl.getLarvas()));
        etPupa.setText(String.valueOf(edl.getPupas()));
        etObs.setText(edl.getObservacao());
        etOrdem.setText(String.valueOf(edl.getOrdem()));

        status = edl.getStatus();

        int sit = edl.getId_situacao();
        switch (sit) {
            case 1:
                chkTrab.setChecked(true);
                break;
            case 2:
                chkFech.setChecked(true);
                break;
            default:
                chkRec.setChecked(true);
                break;
        }

        sit = edl.getId_nivel();
        switch (sit) {
            case 1:
                chkSeca.setChecked(true);
                break;
            case 2:
                chk50.setChecked(true);
                break;
            default:
                chkCheia.setChecked(true);
                break;
        }
    }

    private void addItensOnImovel() {
        Cadastro_edl im = new Cadastro_edl(getActivity());
        id_municipio = Storage.recupera("municipio");
        //  Log.w("Mun/Ativ:",id_municipio+"/"+id_atividade);
        List<String> list = im.combo(id_municipio);
        strCadastro = list;
        valImovel = im.id_Im;
        ArrayAdapter<String> dados = new ArrayAdapter<String>(getActivity(),
                android.R.layout.simple_spinner_item,list);

        dados.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);

        etCadastro.setAdapter(dados);
    }

    public void deletaImovel(View v){
        //Cria o gerador do AlertDialog
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        //define o titulo
        builder.setTitle("Excluir");
        //define a mensagem
        builder.setMessage("Deseja mesmo apagar essa visita?");
        //define um bot�o como positivo
        builder.setPositiveButton("Sim", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface arg0, int arg1) {
                Edl imovel = new Edl(idEdt);
                imovel.delete();
            }
        });
        //define um bot�o como negativo.
        builder.setNegativeButton("Não", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface arg0, int arg1) {
                MyToast toast = new MyToast(requireActivity(), 500);
                toast.show("Ação cancelada!");
            }
        });
        AlertDialog alerta;
        //cria o AlertDialog
        alerta = builder.create();
        //Exibe
        alerta.show();
    }

    public void salvaImovel(View v, int tipo){
        Edl imovel = new Edl(idEdt);
        int exec, nivel;
        int pos = strCadastro.indexOf(etCadastro.getText().toString());
        if(pos<0){
            MyToast toast = new MyToast(requireActivity(), Toast.LENGTH_SHORT);
            toast.show("Obrigatório identificar a EDL. Digite o cadastro ou endereço para abrir a lista.");
        } else {
            imovel.setId_cadastro_edl(Integer.parseInt(valImovel.get(pos)));
            imovel.setLarvas(parseIntOrZero(etLarva));
            imovel.setPupas(parseIntOrZero(etPupa));
            imovel.setObservacao(etObs.getText().toString());
            imovel.setOrdem(parseIntOrZero(etOrdem));
            imovel.setId_municipio(Integer.parseInt(id_municipio));

            ArrayList<Integer> selecionados = new ArrayList<>();

            if (chkCb10.isChecked()) selecionados.add(1);
            if (chkCb11.isChecked()) selecionados.add(2);
            if (chkCb1.isChecked()) selecionados.add(3);
            if (chkCb4.isChecked()) selecionados.add(4);
            if (chkCb12.isChecked()) selecionados.add(5);
            if (chkCb2.isChecked()) selecionados.add(6);
            if (chkCb3.isChecked()) selecionados.add(7);
            if (chkCb6.isChecked()) selecionados.add(8);
            if (chkCb5.isChecked()) selecionados.add(9);
            if (chkCb9.isChecked()) selecionados.add(10);


            String tiposStr = TextUtils.join(",", selecionados);

            imovel.setOcorrencias(tiposStr);

            imovel.setStatus(status);

            imovel.setAgente(Storage.recupera("agente"));
            imovel.setDt_cadastro(Storage.recupera("data"));
            imovel.setId_execucao(Integer.parseInt(Storage.recupera("execucao")));

            int checkedId = rgSituacao.getCheckedRadioButtonId();
            exec = checkedId == R.id.chkTrabalhado ? 1 : checkedId == R.id.chkFechado ? 2 : 3;
            imovel.setId_situacao(exec);

            checkedId = rgNivel.getCheckedRadioButtonId();
            nivel = checkedId == R.id.chkSeca ? 1 : checkedId == R.id.chk50 ? 2 : 3;
            imovel.setId_nivel(nivel);

            if (idEdt == 0) { //so incrementa se nao for edicao
                Storage.insere("ordem", imovel.getOrdem());
            }

            String msg = idEdt > 0 ? "Alterado com sucesso." : "Inserido com sucesso.";
            if (imovel.manipula()) {
                MyToast toast = new MyToast(requireActivity(), 500);
                toast.show(msg);

                    limpa();
            }
        }
    }

    private int parseIntOrZero(EditText et) {
        String texto = et.getText().toString().trim();
        return texto.isEmpty() ? 0 : Integer.parseInt(texto);
    }

    private void limpa(){
        etCadastro.setText(null);
        etOrdem.setText(novoImovel());
        chkTrab.setChecked(true);
        chkCb9.setChecked(false);
        chkCb6.setChecked(false);
        chkCb5.setChecked(false);
        chkCb4.setChecked(false);
        chkCb3.setChecked(false);
        chkCb2.setChecked(false);
        chkCb1.setChecked(false);
        etObs.setText("");
        etLarva.setText("");
        etPupa.setText("");
        chkCheia.setChecked(true);
    }

    private String novoImovel() {
        int im = Storage.recuperaI("ordem") + 1;
        idEdt = (long) 0;
        return String.valueOf(im);
    }
}