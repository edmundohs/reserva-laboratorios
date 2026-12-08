import math
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
from matplotlib.patches import Ellipse, FancyBboxPatch, Rectangle, Circle, Polygon

NAVY="#1F3864"; FILL="#DCE6F1"; FONT="DejaVu Sans"
plt.rcParams["font.family"]=FONT

def actor(ax,x,y,label,fs=11,nonhuman=False):
    ax.add_patch(Circle((x,y+0.55),0.17,fill=False,ec="black",lw=2))
    ax.plot([x,x],[y+0.38,y-0.12],color="black",lw=2)
    ax.plot([x-0.32,x+0.32],[y+0.25,y+0.25],color="black",lw=2)
    ax.plot([x,x-0.25],[y-0.12,y-0.55],color="black",lw=2)
    ax.plot([x,x+0.25],[y-0.12,y-0.55],color="black",lw=2)
    ax.text(x,y-0.75,label,ha="center",va="top",fontsize=fs,fontweight="bold")

def caso(ax,cx,cy,w,h,idc,texto,fs=10.5,slash=False,fc=FILL):
    ax.add_patch(Ellipse((cx,cy),w,h,fc=fc,ec=NAVY,lw=2))
    if idc:
        ax.text(cx,cy+h*0.27,idc,ha="center",va="center",fontsize=fs-1.5,color="#555555")
        ax.text(cx,cy-h*0.08,texto,ha="center",va="center",fontsize=fs,linespacing=1.15)
    else:
        ax.text(cx,cy,texto,ha="center",va="center",fontsize=fs,linespacing=1.15)
    if slash:
        ax.plot([cx-w*0.30,cx-w*0.20],[cy+h*0.28,cy+h*0.38],color=NAVY,lw=0)  # (sin uso)
        # barra diagonal propia de los casos de uso de negocio
        ax.plot([cx-w*0.46,cx-w*0.36],[cy+h*0.12,cy+h*0.30],color=NAVY,lw=0)

def borde(cx,cy,w,h,tx,ty):
    dx,dy=tx-cx,ty-cy
    d=math.hypot(dx/(w/2),dy/(h/2)) or 1
    return cx+dx/d, cy+dy/d

def asoc(ax,p,q,pw,ph,qw,qh,pe=True,qe=True):
    (x1,y1),(x2,y2)=p,q
    a=borde(x1,y1,pw,ph,x2,y2) if pe else (x1,y1)
    b=borde(x2,y2,qw,qh,x1,y1) if qe else (x2,y2)
    ax.plot([a[0],b[0]],[a[1],b[1]],color="black",lw=1.5,zorder=0)

def rel(ax,p,q,pw,ph,qw,qh,estereo,dy=0.0,dx=0.0):
    (x1,y1),(x2,y2)=p,q
    a=borde(x1,y1,pw,ph,x2,y2); b=borde(x2,y2,qw,qh,x1,y1)
    ax.annotate("",xy=b,xytext=a,arrowprops=dict(arrowstyle="->",lw=1.6,linestyle=(0,(5,3)),color="black",shrinkA=0,shrinkB=0))
    mx,my=(a[0]+b[0])/2+dx,(a[1]+b[1])/2+dy
    ax.text(mx,my,estereo,ha="center",va="center",fontsize=9.5,style="italic",
            bbox=dict(fc="white",ec="none",pad=1.5))

def marco(ax,x0,y0,x1,y1,titulo,fs=13):
    ax.add_patch(Rectangle((x0,y0),x1-x0,y1-y0,fill=False,ec=NAVY,lw=3.2))
    ax.text((x0+x1)/2,y1-0.45,titulo,ha="center",va="center",fontsize=fs,fontweight="bold",color=NAVY)


def poly(ax,pts,lw=1.5,color="black",dash=False):
    xs=[p[0] for p in pts]; ys=[p[1] for p in pts]
    if len(pts)>2: ax.plot(xs[:-1],ys[:-1],color=color,lw=lw,solid_capstyle="butt",zorder=1)
    ax.annotate("",xy=pts[-1],xytext=pts[-2],arrowprops=dict(arrowstyle="-|>",lw=lw,color=color,shrinkA=0,shrinkB=0),zorder=1)

# ------------------------------------------------------------------ 03 sistema
def casos_sistema():
    fig,ax=plt.subplots(figsize=(12,11.5)); ax.set_xlim(0,19.5); ax.set_ylim(-0.8,18); ax.axis("off")
    marco(ax,3.4,0.4,15.8,17.6,"Sistema de Reserva de Laboratorios y Equipos")
    L=7.0; R=12.9; WL,HL=4.4,1.45; WR,HR=3.7,1.45
    pos={"CU-10":(L,15.7),"CU-01":(L,13.7),"CU-02":(L,11.7),"CU-03":(L,9.7),"CU-04":(L,7.6),
         "CU-05":(L,5.5),"CU-11":(L,3.6),"CU-06":(L,1.7),
         "CU-07":(R,11.7),"CU-09":(R,9.5),"CU-08":(R,5.8)}
    nom={"CU-10":"Iniciar sesión","CU-01":"Consultar disponibilidad","CU-02":"Solicitar reserva",
         "CU-03":"Cancelar reserva","CU-04":"Aprobar o rechazar\nsolicitud","CU-05":"Gestionar laboratorios\ny equipos",
         "CU-11":"Gestionar usuarios","CU-06":"Ver reporte de uso","CU-07":"Validar\ndisponibilidad",
         "CU-09":"Registrar motivo\nde rechazo","CU-08":"Notificar resultado"}
    dims={}
    for k,(x,y) in pos.items():
        w,h=(WL,HL) if x==L else (WR,HR)
        dims[k]=(w,h); caso(ax,x,y,w,h,k,nom[k])
    est=(1.5,12.0); enc=(1.5,7.6); adm=(1.5,3.4); cor=(17.9,5.8)
    actor(ax,*est,"Estudiante"); actor(ax,*enc,"Encargado de\nlaboratorio"); actor(ax,*adm,"Administrador")
    actor(ax,*cor,"Servicio de\nnotificación")
    def A_(a,cu):
        w,h=dims[cu]; x,y=pos[cu]
        p0=(a[0]+0.45,a[1]+0.25)
        b=borde(x,y,w,h,*p0)
        ax.plot([p0[0],b[0]],[p0[1],b[1]],color="black",lw=1.5,zorder=0)
    for cu in ["CU-01","CU-02","CU-03"]: A_(est,cu)
    A_(enc,"CU-04")
    for cu in ["CU-04","CU-05","CU-11","CU-06"]: A_(adm,cu)
    # CU-10: los tres actores llegan por un tronco comun a la izquierda
    bus=3.85; xl=borde(L,15.7,WL,HL,bus,15.7)[0]
    for a in (est,enc,adm):
        ax.plot([a[0]+0.45,bus],[a[1]+0.25,a[1]+0.25],color="black",lw=1.5,zorder=0)
    ax.plot([bus,bus],[adm[1]+0.25,15.7],color="black",lw=1.5,zorder=0)
    ax.plot([bus,xl],[15.7,15.7],color="black",lw=1.5,zorder=0)
    for a in (est,enc,adm): ax.add_patch(Circle((bus,a[1]+0.25),0.07,color="black"))
    w,h=dims["CU-08"]; x,y=pos["CU-08"]; p0=(cor[0]-0.45,cor[1]+0.25); b=borde(x,y,w,h,*p0)
    ax.plot([p0[0],b[0]],[p0[1],b[1]],color="black",lw=1.5,zorder=0)
    def R_(a,b,t,dx=0,dy=0): rel(ax,pos[a],pos[b],*dims[a],*dims[b],t,dx=dx,dy=dy)
    R_("CU-02","CU-07","«include»")
    R_("CU-04","CU-08","«include»")
    R_("CU-09","CU-04","«extend»")
    ax.text(9.6,-0.35,"Las líneas punteadas son relaciones entre casos de uso (no indican orden). El servicio de notificación es un actor no humano.",
            ha="center",fontsize=9,style="italic",color="#555555")
    fig.savefig("03_casos_uso_sistema.png",dpi=170,bbox_inches="tight",facecolor="white"); plt.close(fig)

# ------------------------------------------------------------------ 02 negocio
def casos_negocio():
    fig,ax=plt.subplots(figsize=(11.5,8.6)); ax.set_xlim(0,18); ax.set_ylim(-0.2,12.6); ax.axis("off")
    marco(ax,4.6,0.6,17.6,12.2,"Proceso de negocio: reserva de laboratorios y equipos (FIEE - UNI)",fs=12)
    W,H=6.8,1.7
    items=[("Consultar la disponibilidad\nde los laboratorios",10.2),
           ("Solicitar el uso de un\nlaboratorio",8.1),
           ("Atender las solicitudes\nde reserva",6.0),
           ("Administrar laboratorios,\nequipos y usuarios",3.9),
           ("Controlar el uso de\nlos recursos",1.8)]
    cx=11.4
    for t,y in items:
        caso(ax,cx,y,W,H,None,t,fs=11)
        ax.plot([cx-W*0.40,cx-W*0.29],[y+H*0.24,y+H*0.36],color=NAVY,lw=2)
    est=(1.8,9.2); enc=(1.8,6.0); adm=(1.8,2.2)
    actor(ax,*est,"Estudiante\n(cliente)"); actor(ax,*enc,"Encargado de\nlaboratorio\n(trabajador)"); actor(ax,*adm,"Administrador\n(trabajador)")
    for who,yy in [(est,10.2),(est,8.1),(enc,6.0),(adm,3.9),(adm,1.8)]:
        p0=(who[0]+0.5,who[1]+0.25); b=borde(cx,yy,W,H,*p0)
        ax.plot([p0[0],b[0]],[p0[1],b[1]],color="black",lw=1.5,zorder=0)
    ax.text(11.1,0.2,"Los casos de uso de negocio describen qué hace la facultad, sin hablar del software.",
            ha="center",fontsize=9,style="italic",color="#555555")
    fig.savefig("02_casos_uso_negocio.png",dpi=170,bbox_inches="tight",facecolor="white"); plt.close(fig)

# ------------------------------------------------------------------ 05 actividades
def actividades():
    fig,ax=plt.subplots(figsize=(9,12.5)); ax.set_xlim(0,9.2); ax.set_ylim(0,12.7); ax.axis("off")
    lanes=[("Estudiante",0.0,2.8),("Sistema",2.8,6.4),("Encargado de laboratorio",6.4,9.2)]
    top=12.7; head=0.6
    for nom,x0,x1 in lanes:
        ax.add_patch(Rectangle((x0,0.05),x1-x0,top-0.1,fill=False,ec=NAVY,lw=1.8))
        ax.add_patch(Rectangle((x0,top-head-0.05),x1-x0,head,fc=NAVY,ec=NAVY,lw=1.8))
        ax.text((x0+x1)/2,top-head/2-0.05,nom,ha="center",va="center",color="white",fontsize=10.5,fontweight="bold")
    cE,cS,cR=1.4,4.6,7.8
    def Y(r): return 11.4-r*0.93-(0.3 if r>=5 else 0)-(0.3 if r>=7 else 0)
    def accion(cx,r,t,w=2.2,h=0.68,fs=8.8):
        ax.add_patch(FancyBboxPatch((cx-w/2,Y(r)-h/2),w,h,boxstyle="round,pad=0.02,rounding_size=0.18",fc=FILL,ec=NAVY,lw=1.6,zorder=2))
        ax.text(cx,Y(r),t,ha="center",va="center",fontsize=fs,linespacing=1.15,zorder=3)
    def decision(cx,r,t,w=1.9,h=1.0):
        ax.add_patch(Polygon([(cx,Y(r)+h/2),(cx+w/2,Y(r)),(cx,Y(r)-h/2),(cx-w/2,Y(r))],fc="#FDF2D0",ec="#7F6000",lw=1.6,zorder=2))
        ax.text(cx,Y(r),t,ha="center",va="center",fontsize=8.4,linespacing=1.1,zorder=3)
    def lab(x,y,t): ax.text(x,y,t,fontsize=8.6,style="italic",ha="center",va="center",bbox=dict(fc="white",ec="none",pad=0.8),zorder=4)
    ax.add_patch(Circle((cE,Y(0)),0.17,fc="black",ec="black"))
    accion(cE,1,"Iniciar sesión\n(correo y contraseña)")
    accion(cS,2,"Validar credenciales y abrir\nla pantalla del estudiante",w=2.8)
    accion(cE,3,"Elegir laboratorio,\nfecha y horario libre")
    decision(cS,4,"¿Horario libre\ny reglas\nválidas?")
    accion(cS,5,"Registrar la solicitud\nen estado Pendiente",w=2.6)
    accion(cR,6,"Revisar solicitudes\npendientes de sus\nlaboratorios",w=2.2,h=0.82)
    decision(cR,7,"¿Aprobar?",w=1.6,h=0.85)
    accion(cR,8,"Indicar el motivo\ndel rechazo",w=2.2)
    accion(cS,9,"Registrar la decisión. Si aprueba,\nbloquea el horario y rechaza\nlas competidoras",w=3.1,h=0.85,fs=8.4)
    accion(cS,10,"Notificar el resultado\nal estudiante",w=2.6)
    accion(cE,10,"Consultar el estado\nen «Mis reservas»")
    ax.add_patch(Circle((cE,Y(11)),0.22,fc="white",ec="black",lw=1.6)); ax.add_patch(Circle((cE,Y(11)),0.12,fc="black",ec="black"))
    poly(ax,[(cE,Y(0)-0.17),(cE,Y(1)+0.34)])
    poly(ax,[(cE+1.1,Y(1)),(cS,Y(1)),(cS,Y(2)+0.34)])
    poly(ax,[(cS-1.4,Y(2)),(cE,Y(2)),(cE,Y(3)+0.34)])
    poly(ax,[(cE+1.1,Y(3)),(cS,Y(3)),(cS,Y(4)+0.5)])
    poly(ax,[(cS,Y(4)-0.5),(cS,Y(5)+0.34)]); lab(cS+0.3,Y(4)-0.62,"Sí")
    poly(ax,[(cS-0.95,Y(4)),(cE,Y(4)),(cE,Y(3)-0.34)]); lab((cS+cE)/2-0.1,Y(4)+0.27,"No: se muestra el motivo")
    poly(ax,[(cS+1.3,Y(5)),(cR,Y(5)),(cR,Y(6)+0.41)])
    poly(ax,[(cR,Y(6)-0.41),(cR,Y(7)+0.425)])
    poly(ax,[(cR,Y(7)-0.425),(cR,Y(8)+0.34)]); lab(cR+0.3,Y(7)-0.58,"No")
    poly(ax,[(cR-0.8,Y(7)),(cS+0.6,Y(7)),(cS+0.6,Y(9)+0.425)]); lab((cR+cS)/2+0.5,Y(7)+0.2,"Sí")
    poly(ax,[(cR-1.1,Y(8)),(cS+1.2,Y(8)),(cS+1.2,Y(9)+0.425)])
    poly(ax,[(cS,Y(9)-0.425),(cS,Y(10)+0.34)])
    poly(ax,[(cS-1.3,Y(10)),(cE+1.1,Y(10))])
    poly(ax,[(cE,Y(10)-0.34),(cE,Y(11)+0.22)])
    fig.savefig("05_actividades.png",dpi=170,bbox_inches="tight",facecolor="white"); plt.close(fig)

if __name__=="__main__":
    casos_sistema(); casos_negocio(); actividades(); print("ok")
