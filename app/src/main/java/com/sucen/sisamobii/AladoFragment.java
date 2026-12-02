package com.sucen.sisamobii;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.net.Uri;
import android.os.Bundle;
import android.provider.Settings;
import androidx.core.app.ActivityCompat;
//import android.app.Fragment;
import androidx.fragment.app.Fragment;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.text.DecimalFormat;
import java.util.List;
import java.util.Objects;

import entidades.Area;
import entidades.Cadastro_edl;
import entidades.Censitario;
import entidades.Imovel;
import entidades.Quarteirao;
import producao.Alado;
import utilitarios.MyToast;
import utilitarios.NumberPicker;
import utilitarios.Storage;

public class AladoFragment extends Fragment {
    EditText etImovelAl, etCasa, etUmidade, etTemperatura, etAmLarva, etAmIntra, etAmPeri;
    TextView tvLat, tvLong;
    Spinner spImovel, spArea, spCens, spQuart;

    LinearLayout bloco9, bloco10;
    Button btSalva, btExclui;

    RadioGroup rgSituacao, rgAtividade9, rgAtividade10;
    NumberPicker npMoradores, npRecLarva;

    RadioButton chkTrab, chkPend, chkPE, chkIE, chkEdl, chkPre, chkPos, chkBri, chkOutra;

    String id_municipio;
    List<String> valImovel, valArea, valCens, valQuart;;
    int MY_PERMISSIONS_REQUEST_GPS;

    int refAtiv, id_atividade;
    private AlertDialog alerta;

    Long idEdt;
    Alado imovel;
    int status;


    private AladoFragmentOld.OnFragmentInteractionListener mListener;

    public AladoFragment() {
        // Required empty public constructor
    }

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        // Inflate the layout for this fragment
        View v = inflater.inflate(R.layout.fragment_alado, container, false);
        idEdt = getArguments() != null ? getArguments().getLong("Id") : 0;
        imovel = new Alado(idEdt);
        refAtiv = Storage.recuperaI("ref_ativ");
        setupComps(v);
        // Updating the action bar title
        //  getActivity().getActionBar().setTitle("Im�vel");
        startGPS(v); //ligar aqui quando tiver GPS
        return v;
    }

    private void setupComps(View v) {
        bloco9 = (LinearLayout) v.findViewById((R.id.bloco9));
        bloco10 = (LinearLayout) v.findViewById((R.id.bloco10));
        spImovel = (Spinner) v.findViewById(R.id.spImovel);
        spArea = (Spinner) v.findViewById(R.id.spArea);
        spArea.setOnItemSelectedListener(onMudaArea);
        spCens = (Spinner) v.findViewById(R.id.spCensitario);
        spCens.setOnItemSelectedListener(onMudaCens);
        spQuart = (Spinner) v.findViewById(R.id.spQuarteirao);
        spQuart.setOnItemSelectedListener(onMudaQuart);

        etImovelAl = (EditText) v.findViewById(R.id.etImovelAl);
        etCasa   = (EditText) v.findViewById(R.id.etCasaAl);
        etUmidade = (EditText) v.findViewById(R.id.txtUmidade);
        etTemperatura = (EditText) v.findViewById(R.id.txtTemperatura);
        etAmLarva = (EditText) v.findViewById(R.id.txtAmLarva);
        etAmIntra = (EditText) v.findViewById(R.id.txtAmIntra);
        etAmPeri = (EditText) v.findViewById(R.id.txtAmPeri);

        rgSituacao = (RadioGroup) v.findViewById(R.id.rgSituacao);
        rgAtividade9 = (RadioGroup) v.findViewById(R.id.rgAlAtividade9);
        rgAtividade10 = (RadioGroup) v.findViewById(R.id.rgAlAtividade10);

        npMoradores = (NumberPicker) v.findViewById(R.id.npMoradores);
        npRecLarva = (NumberPicker) v.findViewById(R.id.npRecipLarva);

        chkTrab = (RadioButton) v.findViewById(R.id.rbTrab);
        chkPend = (RadioButton) v.findViewById(R.id.rbPend);
        chkPE = (RadioButton) v.findViewById(R.id.rbPE);
        chkIE = (RadioButton) v.findViewById(R.id.rbIE);
        chkEdl = (RadioButton) v.findViewById(R.id.rbEdl);
        chkPre = (RadioButton) v.findViewById(R.id.rbPre);
        chkPos = (RadioButton) v.findViewById(R.id.rbPos);
        chkBri = (RadioButton) v.findViewById(R.id.rbBRI);
        chkOutra = (RadioButton) v.findViewById(R.id.rbOt);

        tvLat = (TextView) v.findViewById(R.id.tvlatitude);
        tvLong = (TextView) v.findViewById(R.id.tvLongitude);

        btSalva = (Button) v.findViewById(R.id.btNovoAlado);
        btSalva.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                salvaImovel(v);
            }
        });


        btExclui = (Button) v.findViewById(R.id.btExcluiAlado);
        btExclui.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                apagaImovel(v);
            }
        });

        rgAtividade9.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                RadioButton checkedRadioButton = (RadioButton)group.findViewById(checkedId);
                if(checkedId == R.id.rbPre) {
                    id_atividade = 9;
                } else if(checkedId == R.id.rbPos){
                    id_atividade = 10;
                } else     if(checkedId == R.id.rbBRI){
                    id_atividade = 14;
                } else         if(checkedId == R.id.rbOt){
                    id_atividade = 11;
                }
                id_municipio = Storage.recupera("municipio");
                addItemsOnArea(id_municipio);
            }
        });

        rgAtividade10.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                RadioButton checkedRadioButton = (RadioButton)group.findViewById(checkedId);
                if (checkedId == R.id.rbPE){
                    id_atividade = 1;
                } else if (checkedId == R.id.rbIE){
                    id_atividade = 2;
                } else if (checkedId == R.id.rbEdl){
                    id_atividade = 16;
                }
                addItensOnImovel(String.valueOf(id_atividade));
            }
        });

        if (idEdt > 0) {
            Edita();
            //	etImovel.setText(9);
            btExclui.setEnabled(true);
            //   btConsRec.setEnabled(true);
        } else {
            btExclui.setEnabled(false);
            //   btConsRec.setEnabled(false);
        }

        if (refAtiv == 9){
            bloco9.setVisibility(View.VISIBLE);
            bloco10.setVisibility(View.GONE);
        } else {
            bloco9.setVisibility(View.GONE);
            bloco10.setVisibility(View.VISIBLE);
        }
    }

    private void Edita() {
        Storage.insere("agente",imovel.getAgente());
        Storage.insere("data",imovel.getDt_cadastro());

        etUmidade.setText(imovel.getUmidade().toString());
        etTemperatura.setText(imovel.getTemperatura().toString());
        etAmLarva.setText(imovel.getAm_larva());
        etAmIntra.setText(imovel.getAm_intra());
        etAmPeri.setText(imovel.getAm_peri());
        etCasa.setText(imovel.getCasa());
        etImovelAl.setText(String.valueOf(imovel.getImovel()));
        npMoradores.setValue(imovel.getMoradores());
        npRecLarva.setValue(imovel.getRec_larva());

        status = imovel.getStatus();

        int sit = imovel.getId_situacao();
        switch (sit) {
            case 1:
                chkTrab.setChecked(true);
                break;
            case 2:
                chkPend.setChecked(true);
                break;
        }
        refAtiv = imovel.getRef_ativ();
        sit = imovel.getId_atividade();
        switch (sit) {
            case 1:
                chkPE.setChecked(true);
                break;
            case 2:
                chkIE.setChecked(true);
                break;
            case 16:
                chkEdl.setChecked(true);
                break;
            case 9:
                chkPre.setChecked(true);
                break;
            case 10:
                chkPos.setChecked(true);
                break;
            case 14:
                chkBri.setChecked(true);
                break;
            case 11:
                chkOutra.setChecked(true);
                break;
        }
        if(refAtiv == 10){
            int prod = valImovel.indexOf(Integer.toString(imovel.getId_imovel()));
            spImovel.setSelection(prod);
        } else {
            String idQt = Integer.toString(imovel.getId_quarteirao());
            Quarteirao quart = new Quarteirao(getContext());
            String[] vals = quart.getAncestraisPorQuarteirao(idQt);

            spArea.setOnItemSelectedListener(null);
            spCens.setOnItemSelectedListener(null);

            // 2. Faz o preenchimento direto e seguro sem que o listener interfira
            int posArea = valArea.indexOf(vals[1]);
            spArea.setSelection(posArea);

            addItemsOnCens(vals[1]);
            int posCens = valCens.indexOf(vals[0]);
            spCens.setSelection(posCens);

            addItemsOnQuart(vals[0]);
            int posQuart = valQuart.indexOf(idQt);
            spQuart.setSelection(posQuart);

            spQuart.post(() -> {
                spArea.setOnItemSelectedListener(onMudaArea);
                spCens.setOnItemSelectedListener(onMudaCens);
            });

        }

    }

    private void limpa() {
        if(refAtiv == 10){
            spImovel.setSelection(0);
        } else {
            etCasa.setText(null);
        }
        String newIm = Integer.toString(imovel.getImovel() + 1);
        etImovelAl.setText(newIm);
        npMoradores.setValue(0);
        npRecLarva.setValue(0);
        etAmLarva.setText(null);
        etAmIntra.setText(null);
        etAmPeri.setText(null);

        idEdt = 0L;
    }

    public void salvaImovel(View v){
        Alado imovel = new Alado(idEdt);
        int sit = 1;
        if (refAtiv == 9){
            imovel.setId_quarteirao(Integer.parseInt(valQuart.get(spQuart.getSelectedItemPosition())));
            imovel.setImovel(Integer.parseInt(etImovelAl.getText().toString()));
            imovel.setCasa(etCasa.getText().toString());
            imovel.setId_imovel(0);
        } else {
            imovel.setId_imovel(Integer.parseInt(valImovel.get(spImovel.getSelectedItemPosition())));
            imovel.setId_quarteirao(0);
            imovel.setImovel(0);
            imovel.setCasa("");
        }
        imovel.setRef_ativ(refAtiv);
        imovel.setId_atividade(id_atividade);
        imovel.setUmidade(Float.parseFloat(etUmidade.getText().toString()));
        imovel.setTemperatura(Float.parseFloat(etTemperatura.getText().toString()));
        imovel.setMoradores(npMoradores.getValue());
        imovel.setRec_larva(npRecLarva.getValue());
        imovel.setAm_larva(etAmLarva.getText().toString());
        imovel.setAm_intra(etAmIntra.getText().toString());
        imovel.setAm_peri(etAmPeri.getText().toString());


        imovel.setAgente(Storage.recupera("agente"));
        imovel.setDt_cadastro(Storage.recupera("data"));
        imovel.setId_municipio(Integer.parseInt(Storage.recupera("municipio")));
        imovel.setId_atividade(Integer.parseInt(Storage.recupera("atividade")));
        imovel.setId_execucao(Integer.parseInt(Storage.recupera("execucao")));
        imovel.setLatitude((String) tvLat.getText());
        imovel.setLongitude((String) tvLong.getText());
        imovel.setStatus(status);

        if (idEdt == 0) { //so incrementa se nao for edicao
            Storage.insere("imovel", imovel.getId_imovel());
        }

        int checkedId = rgSituacao.getCheckedRadioButtonId();
        if (checkedId == R.id.rbTrab) {
            sit = 1;
        } else if (checkedId == R.id.rbPend) {
            sit = 2;
        }
        imovel.setId_situacao(sit);

        imovel.setId_atividade(id_atividade);

        String msg = idEdt > 0 ? "Alterado com sucesso." : "Inserido com sucesso.";
        if (imovel.manipula()) {
            MyToast toast = new MyToast(requireActivity(), 500);
            toast.show(msg);
            limpa();
        }

    }

    /*private void limpa(){
        etImovel.setText(novoImovel());
        etCasa.setText("");
        chkTrab.setChecked(true);
        npMoradores.setValue(0);
        npRecLarva.setValue(0);
        etUmidade.setText("");
        etTemperatura.setText("");
        etAmLarva.setText("");
        etAmIntra.setText("");
        etAmPeri.setText("");
    }*/

    private void apagaImovel(View v) {
        //Cria o gerador do AlertDialog
        AlertDialog.Builder builder = new AlertDialog.Builder(getActivity());
        //define o titulo
        builder.setTitle("Excluir");
        //define a mensagem
        builder.setMessage("Deseja mesmo apagar esse imovel?");
        //define um bot�o como positivo
        builder.setPositiveButton("Sim", new DialogInterface.OnClickListener() {
            public void onClick(DialogInterface arg0, int arg1) {
                Alado imovel = new Alado(idEdt);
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
        //cria o AlertDialog
        alerta = builder.create();
        //Exibe
        alerta.show();

    }

    private void addItemsOnArea(String mun) {
        Area area = new Area(getActivity());

        List<String> list = area.combo(mun);
        valArea = area.id_Area;
        ArrayAdapter<String> dados = new ArrayAdapter<String>(requireActivity(), android.R.layout.simple_spinner_item,list);

        dados.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spArea.setAdapter(dados);
    }

    AdapterView.OnItemSelectedListener onMudaArea = new AdapterView.OnItemSelectedListener() {

        @Override
        public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
            addItemsOnCens(valArea.get(position));
        }

        @Override
        public void onNothingSelected(AdapterView<?> arg0) {
            // TODO Auto-generated method stub
        }

    };

    private void addItemsOnCens(String area) {
        Censitario cens = new Censitario(getActivity());

        List<String> list = cens.combo(area);
        valCens = cens.id_Cens;
        ArrayAdapter<String> dados = new ArrayAdapter<String>(requireActivity(), android.R.layout.simple_spinner_item,list);

        dados.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spCens.setAdapter(dados);
    }

    AdapterView.OnItemSelectedListener onMudaCens = new AdapterView.OnItemSelectedListener() {
        @Override
        public void onItemSelected(AdapterView<?> parent, View v, int position, long id) {
            addItemsOnQuart(valCens.get(position));
        }

        @Override
        public void onNothingSelected(AdapterView<?> arg0) {
            // TODO Auto-generated method stub
        }
    };

    private void addItemsOnQuart(String cens) {
        Quarteirao quart = new Quarteirao(getActivity());
//mudar aqui
        List<String> list = quart.combo(cens, refAtiv);
        valQuart = quart.id_Quart;
        ArrayAdapter<String> dados = new ArrayAdapter<String>(requireActivity(), android.R.layout.simple_spinner_item,list);

        dados.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spQuart.setAdapter(dados);
    }

    AdapterView.OnItemSelectedListener onMudaQuart = new AdapterView.OnItemSelectedListener() {

        @Override
        public void onItemSelected(AdapterView<?> arg0, View arg1, int arg2, long arg3) {
            // TODO Auto-generated method stub

        }

        @Override
        public void onNothingSelected(AdapterView<?> arg0) {
            // TODO Auto-generated method stub

        }

    };


    private void addItensOnImovel(String subAtiv) {


        id_municipio = Storage.recupera("municipio");
        List<String> list = null;
        if (Objects.equals(subAtiv, "16")){
            Cadastro_edl im = new Cadastro_edl(requireActivity());
             list = im.combo(id_municipio);
            valImovel = im.id_Im;
        } else {
            Imovel im = new Imovel(getActivity());
             list = im.combo(id_municipio,subAtiv);
            valImovel = im.id_Im;
        }


        ArrayAdapter<String> dados = new ArrayAdapter<String>(requireActivity(),
                android.R.layout.simple_spinner_item,list);

        dados.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spImovel.setAdapter(dados);
    }

    // TODO: Rename method, update argument and hook method into UI event
    public void onButtonPressed(Uri uri) {
        if (mListener != null) {
            mListener.onFragmentInteraction(uri);
        }
    }

    @Override
    public void onAttach(Context context) {
        super.onAttach(context);
        if (context instanceof AladoFragmentOld.OnFragmentInteractionListener) {
            mListener = (AladoFragmentOld.OnFragmentInteractionListener) context;
        } else {
            throw new RuntimeException(context.toString()
                    + " must implement OnFragmentInteractionListener");
        }
    }

    @Override
    public void onDetach() {
        super.onDetach();
        mListener = null;
    }

    public void startGPS(View v) {
        final View v1 = v;
        Context ctx = getActivity();
        LocationManager lManager = (LocationManager) ctx.getSystemService(Context.LOCATION_SERVICE);

        boolean enabled = lManager.isProviderEnabled(LocationManager.GPS_PROVIDER);
        if (!enabled) {
            Intent intent = new Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS);
            startActivity(intent);
        } else {
            LocationListener lListener = new LocationListener() {

                public void onProviderEnabled(String provider) {
                }

                public void onProviderDisabled(String provider) {
                }

                @Override
                public void onLocationChanged(Location locat) {
                    updateView(locat, v1);
                }
            };
            if (ActivityCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED
                    && ActivityCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_COARSE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                if (ActivityCompat.shouldShowRequestPermissionRationale(getActivity(),
                        Manifest.permission.ACCESS_FINE_LOCATION)) {
                } else {
                    ActivityCompat.requestPermissions(getActivity(),
                            new String[]{Manifest.permission.ACCESS_FINE_LOCATION},
                            MY_PERMISSIONS_REQUEST_GPS);
                }

                //  MyToast toast = new MyToast(ctx, Toast.LENGTH_SHORT);
                // toast.show("É necessário autorizar o uso do GPS");
                return;
            }
            lManager.requestLocationUpdates(LocationManager.GPS_PROVIDER, 0, 0, lListener);
            //lManager.requestLocationUpdates(LocationManager.NETWORK_PROVIDER,0,0,lListener);
        }
    }

    //  M�todo que faz a atualiza��o da tela para o usu�rio.
    public void updateView(Location locat, View v){
        DecimalFormat df = new DecimalFormat("##0.00000");

        Double latitude 	= locat.getLatitude();
        Double longitude 	= locat.getLongitude();

        tvLat.setText(df.format(latitude));
        tvLong.setText(df.format(longitude));
    }

    public interface OnFragmentInteractionListener {
        // TODO: Update argument type and name
        void onFragmentInteraction(Uri uri);
    }
}